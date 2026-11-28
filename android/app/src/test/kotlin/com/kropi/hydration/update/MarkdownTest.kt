package com.kropi.hydration.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownTest {
    private fun spans(vararg s: MdSpan) = s.toList()

    @Test
    fun headingsAndParagraphsAreSeparated() {
        val blocks = Markdown.parse("## Nowości\n\nPierwsza linia\ndruga linia\n\n### Poprawki")
        assertEquals(MdBlock.Heading(2, spans(MdSpan("Nowości"))), blocks[0])
        assertEquals(MdBlock.Paragraph(spans(MdSpan("Pierwsza linia druga linia"))), blocks[1])
        assertEquals(MdBlock.Heading(3, spans(MdSpan("Poprawki"))), blocks[2])
    }

    @Test
    fun boldItalicAndCodeInsideABullet() {
        val b = Markdown.parse("- **Pogoda:** cel bierze `maks_c` z *prognozy*")[0] as MdBlock.Bullet
        assertEquals("•", b.marker)
        assertEquals(
            spans(MdSpan("Pogoda:", bold = true), MdSpan(" cel bierze "), MdSpan("maks_c", code = true), MdSpan(" z "), MdSpan("prognozy", italic = true)),
            b.spans,
        )
    }

    @Test
    fun releaseNotesFromGithubRenderWithoutRawMarkers() {
        val notes = """
            ## Nowości
            - **Seria z tarczą:** jedna tarcza na start.
            - Zwykły punkt

            **Uwaga:** cel może się zmieniać.

            Aplikacja podpisana tym samym kluczem co Szpila — aktualizacja instaluje się na miejscu.
        """.trimIndent()
        val plain = Markdown.plain(Markdown.parse(notes))
        assertTrue("**" !in plain && "## " !in plain)
        assertTrue("Seria z tarczą: jedna tarcza na start." in plain)
        assertTrue("Uwaga: cel może się zmieniać." in plain)
    }

    @Test
    fun numberedAndNestedLists() {
        val blocks = Markdown.parse("1. pierwszy\n2. drugi\n  - zagnieżdżony")
        assertEquals(MdBlock.Bullet("1.", spans(MdSpan("pierwszy")), 0), blocks[0])
        assertEquals(MdBlock.Bullet("2.", spans(MdSpan("drugi")), 0), blocks[1])
        assertEquals(MdBlock.Bullet("•", spans(MdSpan("zagnieżdżony")), 1), blocks[2])
    }

    @Test
    fun indentedContinuationJoinsTheBullet() {
        val blocks = Markdown.parse("- długi punkt\n  ciąg dalszy")
        assertEquals(1, blocks.size)
        assertEquals("długi punkt ciąg dalszy", (blocks[0] as MdBlock.Bullet).spans.joinToString("") { it.text })
    }

    @Test
    fun linksAreKeptOnlyOverHttps() {
        val s = Markdown.inline("zobacz [wydania](https://github.com/x/y/releases) i [zły](javascript:alert(1))")
        assertEquals("https://github.com/x/y/releases", s.first { it.text == "wydania" }.link)
        assertEquals(1, s.count { it.link != null })
        assertTrue(s.joinToString("") { it.text }.contains("zły"))
        assertNull(s.firstOrNull { it.text.contains("javascript") }?.link)
        assertTrue(Markdown.safeLink("https://example.com"))
        assertTrue(!Markdown.safeLink("http://example.com"))
        assertTrue(!Markdown.safeLink("intent://x"))
    }

    @Test
    fun snakeCaseAndStrayMarkersStayLiteral() {
        assertEquals("zmienna_testowa i 2 * 3", Markdown.inline("zmienna_testowa i 2 * 3").joinToString("") { it.text })
        assertEquals(spans(MdSpan("niedomknięte **pogrubienie")), Markdown.inline("niedomknięte **pogrubienie"))
    }

    @Test
    fun escapedMarkersAreLiteral() {
        assertEquals("*nie kursywa*", Markdown.inline("\\*nie kursywa\\*").joinToString("") { it.text })
    }

    @Test
    fun codeBlocksQuotesRulesAndComments() {
        val blocks = Markdown.parse("tekst\n\n```\nval a = 1\n  b\n```\n\n> cytat\n\n---\n<!-- ukryte -->\nkoniec")
        assertEquals(MdBlock.Code(listOf("val a = 1", "  b")), blocks[1])
        assertEquals(MdBlock.Quote(spans(MdSpan("cytat"))), blocks[2])
        assertEquals(MdBlock.Rule, blocks[3])
        assertEquals(MdBlock.Paragraph(spans(MdSpan("koniec"))), blocks[4])
        assertEquals(5, blocks.size)
    }

    @Test
    fun hostileInputDoesNotCrash() {
        val nasty = listOf("[", "[]()", "[a](", "**", "****", "`", "```", "<!--", "# ", "- ", "* *", "\\", "_", "*a", "a*", "[a](b)(c)", "\u0000", "> > >")
        for (n in nasty) Markdown.parse(n)
        Markdown.parse("a".repeat(100_000))
        Markdown.parse("*".repeat(5_000) + "_".repeat(5_000))
    }

    @Test
    fun windowsLineEndingsWork() {
        assertEquals(2, Markdown.parse("## A\r\n- b").size)
    }
}
