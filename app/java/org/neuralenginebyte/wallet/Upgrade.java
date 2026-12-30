package org.neuralenginebyte.wallet;

import android.content.pm.ApplicationInfo;
import android.view.Gravity;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

/** The upgrade of the address of the wallet (spec/pq-locks.md of the project, section 6): the address is closed to
 *  its Ed25519 key, then 100 blocks later it takes a key of two parts, ML-DSA-65 and Ed25519. The address stays the
 *  same.
 *
 *  The second step publishes the signing half of the old Ed25519 key. That is safe on the network where the address
 *  is closed and nowhere else: the state of the address must come from the node, never from what the phone
 *  remembers. neb-wallet reads it with the balance and makes both transactions. */
final class Upgrade {
    /** A step that is in no block after this many blocks can be asked for again. */
    private static final int RETRY = 10;

    private final MainActivity a;
    /** What neb-wallet says of the address: open, waiting BLOCK, finish, done, multisig, little or unknown. */
    private String state = "", held = "";
    private String chain = "";
    private boolean offline;
    private long height, sentAt;
    /** The state in which the last step was given to the node; empty when there is none. */
    private String sent = "";

    Upgrade(MainActivity a) {
        this.a = a;
    }

    /** Reads the output of `balance`. */
    void read(String out, boolean fromMemory) {
        state = stateOf(out);
        held = MainActivity.group(out, "held\\s+([0-9.]+) NEB");
        chain = MainActivity.group(out, "chain\\s+(\\w+)");
        String h = MainActivity.group(out, "height\\s+(\\d+)");
        height = h.isEmpty() ? 0 : Long.parseLong(h);
        offline = fromMemory;
    }

    private static String stateOf(String out) {
        return MainActivity.group(out, "upgrade\\s+(\\w+(?: \\d+)?)");
    }

    void clear() {
        state = held = chain = sent = "";
    }

    boolean done() {
        return state.equals("done");
    }

    /** The coins of the closed address, on the home screen. True when there are some. */
    boolean coins(LinearLayout card) {
        if (held.isEmpty()) return false;
        a.line(card, "On hold   + " + (a.hidden ? "****" : held) + " NEB", 14, MainActivity.GREEN);
        a.line(card, "You can send them once you finish the address upgrade.", 12, MainActivity.GREY);
        return true;
    }

    /** The button of the home screen that leads to the upgrade. */
    void button(LinearLayout into) {
        if (state.isEmpty() || done()) return;
        boolean finish = state.equals("finish");
        String label = finish ? "Finish the upgrade" : state.startsWith("waiting")
                ? "Upgrade: next step at block " + from() : "Upgrade my address";
        a.button(into, label, finish, () -> a.go(MainActivity.UPGRADE));
    }

    private String from() {
        return state.substring(state.indexOf(' ') + 1);
    }

    /** Why no step can be taken now; null when one can, or when the address only waits. */
    private String blocked() {
        // a test build upgrades on a test chain too
        boolean test = (a.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (offline) return "The upgrade needs internet: the node has to say where the address stands.";
        if (state.equals("unknown")) {
            return "This node can't tell whether an address is closed. Use a neb-node 1.2.0 or later.";
        }
        if (!chain.equals(Node.MAINNET) && !test) {
            return "This node is on another network. You can only upgrade an address on the main network.";
        }
        if (state.equals("multisig")) {
            return "This key also holds coins at a multisig address, and the upgrade would let anyone take them. Send "
                    + "them away first.";
        }
        if (state.equals("little")) {
            return held.isEmpty() ? "The address needs one spendable coin of 0.00081 NEB or more to pay both fees."
                    : "The address is closed. It needs one coin of 0.00071 NEB or more to pay the last fee.";
        }
        if (state.equals("open")) {
            for (JSONObject p : Pending.all()) {
                if (p.optBoolean("paid")) {
                    return "A payment you made is still under Pending, and the upgrade would cancel it. Wait until it "
                            + "is in a block, or forget it.";
                }
            }
        }
        return null;
    }

    void screen(LinearLayout body, LinearLayout bottom) {
        LinearLayout c = a.card(body);
        String why = blocked();
        boolean waits = !sent.isEmpty() && sent.equals(state) && height < sentAt + RETRY;
        boolean open = state.equals("open"), finish = state.equals("finish");
        if (waits) {
            a.line(c, "Sent. It counts once it's in a block, in about a minute.", 14, MainActivity.GREEN);
        } else if (done()) {
            a.line(c, "This address is upgraded: ML-DSA-65 and Ed25519 spend it together.", 14, MainActivity.GREEN);
        } else if (why != null) {
            a.line(c, why, 14, MainActivity.WHITE);
        } else if (open) {
            a.line(c, "After the upgrade, you spend from this address with two signatures together: ML-DSA-65 "
                    + "(FIPS 204) and Ed25519.", 14, MainActivity.WHITE);
            a.line(c, "Your address and your secret key stay the same, and you can keep receiving.", 13,
                    MainActivity.GREY);
            a.line(c, "You can't send from this address for 100 blocks, about 1 hour 40 minutes. Come back here "
                    + "after that to finish.", 13, MainActivity.GREY);
            a.line(c, "Fees: 0.0001 NEB now, 0.0007 NEB at the end.", 13, MainActivity.GREY);
            a.line(c, "You can't undo it. Older wallet versions can't send from an upgraded address.", 13,
                    MainActivity.GREY);
            a.line(c, "If you just sent a payment, wait until it's in a block.", 13, MainActivity.GREY);
        } else if (finish) {
            a.line(c, "The address is ready for its new key.", 14, MainActivity.WHITE);
            a.line(c, "Fee: 0.0007 NEB. You can send again after the next block.", 13, MainActivity.GREY);
            a.line(c, "This step makes the old Ed25519 key public. That key can't spend this address anymore.", 13,
                    MainActivity.GREY);
            a.line(c, "The wallet trusts the node to say that the address is closed. For a large amount, use your own "
                    + "node.", 13, MainActivity.GREY);
        } else if (state.startsWith("waiting")) {
            a.line(c, "The address is closed. You can finish at block " + from() + ".", 14, MainActivity.WHITE);
            a.line(c, "The chain is at block " + height + ". You can still receive on this address.", 13,
                    MainActivity.GREY);
        } else {
            a.line(c, "No figure yet.", 14, MainActivity.WHITE);
        }
        if (waits || why != null || !(open || finish)) {
            a.button(bottom, "Refresh", false, a::refresh);
            return;
        }
        CheckBox only = new CheckBox(a);
        only.setText("I only use this key on this network, and it isn't part of a multisig address. The upgrade makes "
                + "the old key public: anyone could take coins it holds anywhere else.");
        only.setTextSize(13);
        only.setTextColor(MainActivity.color(MainActivity.WHITE));
        only.setTypeface(android.graphics.Typeface.MONOSPACE);
        only.setGravity(Gravity.TOP);
        only.setButtonTintList(android.content.res.ColorStateList.valueOf(MainActivity.color(MainActivity.GREEN)));
        only.setPadding(a.px(8), a.px(6), 0, 0);
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(-1, -2);
        at.topMargin = a.px(16);
        body.addView(only, at);
        TextView go = a.button(bottom, open ? "Start the upgrade" : "Finish the upgrade", true, () -> step(open));
        go.setEnabled(false);
        go.setAlpha(0.4f);
        only.setOnCheckedChangeListener((v, yes) -> {
            go.setEnabled(yes);
            go.setAlpha(yes ? 1 : 0.4f);
        });
    }

    /** Takes the step on the screen and no other one: the node is asked again first. */
    private void step(boolean open) {
        String agreed = state, pw = a.password, file = a.walletFile.getPath();
        a.work(() -> {
            String now = Wallet.run(a, pw, "--rpc", a.rpc(), "--wallet", file, "balance");
            if (Node.offline) throw new Exception("No internet now. Nothing was sent.");
            if (!stateOf(now).equals(agreed) || !MainActivity.group(now, "chain\\s+(\\w+)").equals(chain)) {
                throw new Exception("The address changed since the last refresh. Refresh and look again.");
            }
            return open ? Wallet.run(a, pw, "--rpc", a.rpc(), "--wallet", file, "close")
                    : Wallet.run(a, pw, "--rpc", a.rpc(), "--wallet", file, "attach", "--key-on-this-network-only");
        }, out -> {
            sent = agreed;
            sentAt = height;
            a.render();
            a.refresh();
        }, a::error);
    }
}
