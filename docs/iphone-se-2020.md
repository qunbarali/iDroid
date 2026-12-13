# iPhone SE (2020) port — feasibility and state

Experimental branch `iphone-se-2020`, based on `oneplus-8t-android13`.
Not yet booted on any device. Do not merge until a boot is proven.

## Why this is feasible at all

The original ask was iOS 26 for the iPhone SE (2nd generation, 2020;
iPhone12,8, A13, board D79AP). That would have meant retuning ikernel,
fwprep's binary patches and the registry to a different OS build.

It turns out the SE (2020) also receives **iOS 27.2.1 (24B156)** — the exact
build iDroid already targets for iPhone14,7. Its IPSW
(`iPhone12,8_27.2.1_24B156_Restore.ipsw`, 10,945,473,766 bytes, signed) has
the same layout: an OS cryptex of the same size (2,415,919,104 bytes) and a
System volume (7,985,954,816 bytes). So this is a *device* port like the
iPad mini (6th generation), not an OS port: ikernel's syscall/ABI work and
fwprep's cache patches for 24B156 should carry over unchanged.

## What this branch changes

- `app/.../Device.java`: new `SE` device (iPhone12,8, iOS 27.2.1/24B156,
  subdirectory `se`, panel 750x1334), listed in the setup guide, `ios()`.
  IPSW members/sizes read from the IPSW's ZIP directory on Apple's CDN
  (range requests only; no firmware downloaded or committed):
  `DeviceTree.d79ap.im4p` (43,419 packed / 43,453 unpacked),
  `141-10458-235.dmg.aea` (cryptex), `141-09924-224.dmg.aea` (System).
- `tools/fwprep/install.go`: firmware set for iPhone12,8.
- `tools/fwprep/identity.go`: panel 750x1334 @326ppi, so ikernel answers
  with the SE's identity (machine/board/target-type from its device tree).
- `tools/fwprep/registry.go`: SE fills (chip-id 0x8030, board-id 0x10,
  regulatory model A2275) and `display-scale` 2 (@2x, 375x667 points),
  with the phone's fuse state for the phone's activation reason.

## Known unknowns / next steps

1. First install + boot on a real device (OnePlus 8T branch base): does
   fwprep extract the SE System volume, does the shared cache patch apply,
   does SpringBoard reach the Home Screen at 750x1334?
2. A13 vs A15: the SE's dyld cache is built for arm64e with A13 feature
   assumptions; the host CPU feature emulation (jscvt/paca/pacg) is the
   same path as the phone's, but this is unproven for the SE cache.
3. Home button / Touch ID: the SE has no Face ID; guest daemons may probe
   for biometric hardware the registry does not publish.
4. `Kernel.java` only applies PhoneDisplay options to `Device.PHONE`;
   the SE uses its identity panel geometry.
5. Install weights/storage figures are copied from the phone; adjust
   after a real install.
