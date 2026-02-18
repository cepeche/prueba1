package com.cepeche.prueba1

/**
 * BeeWi Mini Cooper S — Bluetooth SPP command set.
 *
 * Protocol summary
 * ─────────────────
 * Transport : Classic Bluetooth 2.0+EDR, RFCOMM/SPP
 * UUID      : 00001101-0000-1000-8000-00805F9B34FB
 * Init      : send bytes [0xFF, 0xFF] immediately after connecting, then wait ~200 ms
 * Commands  : single-byte writes; up to 2 can be active simultaneously
 *             (e.g. FORWARD + RIGHT is valid)
 *
 * Reverse-engineered from:
 *   https://github.com/jimmckeeth/BeeMiniCtrl  (Pascal/Delphi, original by bit Time Software)
 *   https://github.com/RolandasRazma/RRBee     (iOS/Objective-C)
 */
enum class ControlCommand(val byte: Byte) {
    FORWARD_STOP(0x00),
    FORWARD(0x01),
    BACK_STOP(0x02),
    BACK(0x03),
    LEFT_STOP(0x04),
    LEFT(0x05),
    RIGHT_STOP(0x06),
    RIGHT(0x07),
}
