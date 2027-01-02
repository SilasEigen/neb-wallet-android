# Changelog

## 0.3.0 - 2027-01-02

Built against NEB 1.3.0, for the network upgrade at block 72390 of the main network.

- From block 72390 an address that wasn't upgraded no longer takes its Ed25519 signature alone. Its coins show as "On hold" for 100 blocks, and you can send them from block 72490.
- From block 72490 your first payment from that address gives it its new key, ML-DSA-65 (FIPS 204) and Ed25519 together. The address stays the same. That payment takes longer to prepare and its fee is about 0.0007 NEB. There's no upgrade step to take.
- "Upgrade my address" stays on the home screen until block 72390. An address closed before that block finishes its upgrade as before.
- That first payment is too large to send by Bluetooth. Make a payment with internet first.

## 0.2.0 - 2026-12-30

- "Upgrade my address" on the home screen: your address takes ML-DSA-65 (FIPS 204) and Ed25519 signatures together, and stays the same. It takes two steps, 100 blocks apart, and costs 0.0008 NEB in fees. You can't send from the address between the two steps, and you can't undo it.
- Coins at an address in the middle of an upgrade show as "On hold" and no longer count as spendable.

## 0.1.1 - 2026-12-11

Built against NEB 1.2.0.

- Send pays a 63-character address, the kind that starts with `neb1q`. The chain takes these payments from block 41940.
- Installs over 0.1.0 and keeps the key.

## 0.1.0 - 2026-11-23

First version, built against NEB 1.0.5.

- A key created on the phone or imported, encrypted with a password.
- The balance, read from the project's public node or from a node you set.
- Receive with the address as text and as a QR code. Send with a review window.
- A payment from one phone to another over Bluetooth Low Energy. Both phones keep the signed payment and give it to the network once they have internet.
- With no internet, the wallet signs with the coins it saw last and sets aside the coins of a payment that is waiting for a block.
- Android 10 or later, arm64.
