import RustLang
import Testing
import UnicodeIdent

private typealias RustChar = ExportedKotlinPackages.io.github.kotlinmania.rustlang.core.char.RustChar

@Suite struct UnicodeIdentExportTests {
    @Test func asciiLettersStartAndContinueIdentifiers() {
        for scalar in "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".unicodeScalars {
            let ch = RustChar(value: scalar.value)
            #expect(isXidStart(ch: ch))
            #expect(isXidContinue(ch: ch))
        }
    }

    @Test func digitsAndUnderscoreOnlyContinueIdentifiers() {
        for scalar in "0123456789_".unicodeScalars {
            let ch = RustChar(value: scalar.value)
            #expect(!isXidStart(ch: ch))
            #expect(isXidContinue(ch: ch))
        }
        for scalar in " !@#$%^&*()-+=".unicodeScalars {
            let ch = RustChar(value: scalar.value)
            #expect(!isXidStart(ch: ch))
            #expect(!isXidContinue(ch: ch))
        }
    }

    @Test func nonAsciiLettersStartIdentifiers() {
        for scalar in "α中é".unicodeScalars {
            let ch = RustChar(value: scalar.value)
            #expect(isXidStart(ch: ch))
            #expect(isXidContinue(ch: ch))
        }
    }

    @Test func supplementaryScalarsAndInvalidCodePoints() {
        // Supplementary plane XID_Start + XID_Continue scalars (Deseret U+10400, CJK Ext B U+20000)
        for cp: UInt32 in [0x10400, 0x20000] {
            let ch = RustChar(value: cp)
            #expect(isXidStart(ch: ch))
            #expect(isXidContinue(ch: ch))
        }
        // Variation Selector-17 (U+E0100) is XID_Continue only
        let vs17 = RustChar(value: 0xE0100)
        #expect(!isXidStart(ch: vs17))
        #expect(isXidContinue(ch: vs17))
        // Emoji (U+1F600) is neither XID_Start nor XID_Continue
        let emoji = RustChar(value: 0x1F600)
        #expect(!isXidStart(ch: emoji))
        #expect(!isXidContinue(ch: emoji))
        // Invalid Unicode scalars (surrogates, > U+10FFFF) are rejected by RustChar.fromU32
        for cp: UInt32 in [0xD800, 0xDFFF, 0x110000] {
            #expect(RustChar.Companion.shared.fromU32(i: cp) == nil)
        }
    }
}
