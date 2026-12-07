import Testing
import UnicodeIdent

@Suite struct UnicodeIdentExportTests {
    @Test func asciiLettersStartAndContinueIdentifiers() {
        for ch in "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".utf16 {
            #expect(isXidStart(ch: ch))
            #expect(isXidContinue(ch: ch))
        }
    }

    @Test func digitsAndUnderscoreOnlyContinueIdentifiers() {
        for ch in "0123456789_".utf16 {
            #expect(!isXidStart(ch: ch))
            #expect(isXidContinue(ch: ch))
        }
        for ch in " !@#$%^&*()-+=".utf16 {
            #expect(!isXidStart(ch: ch))
            #expect(!isXidContinue(ch: ch))
        }
    }

    @Test func nonAsciiLettersStartIdentifiers() {
        for ch in "α中é".utf16 {
            #expect(isXidStart(ch: ch))
            #expect(isXidContinue(ch: ch))
        }
    }

    @Test func supplementaryScalarsAndInvalidCodePoints() {
        // Supplementary plane XID_Start + XID_Continue scalars (Deseret U+10400, CJK Ext B U+20000)
        for cp: Int32 in [0x10400, 0x20000] {
            #expect(isXidStartCodePoint(cp: cp))
            #expect(isXidContinueCodePoint(cp: cp))
        }
        // Variation Selector-17 (U+E0100) is XID_Continue only
        #expect(!isXidStartCodePoint(cp: 0xE0100))
        #expect(isXidContinueCodePoint(cp: 0xE0100))
        // Emoji (U+1F600) and invalid Unicode scalars (negative, surrogates, > U+10FFFF) are rejected
        for cp: Int32 in [0x1F600, -1, 0xD800, 0xDFFF, 0x110000] {
            #expect(!isXidStartCodePoint(cp: cp))
            #expect(!isXidContinueCodePoint(cp: cp))
        }
    }
}
