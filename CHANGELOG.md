# Changelog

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
