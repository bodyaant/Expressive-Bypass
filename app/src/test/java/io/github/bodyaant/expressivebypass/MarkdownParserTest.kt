package io.github.bodyaant.expressivebypass

import io.github.bodyaant.expressivebypass.ui.components.markdown.MarkdownElement
import io.github.bodyaant.expressivebypass.ui.components.markdown.MarkdownParser
import io.github.bodyaant.expressivebypass.ui.components.markdown.MarkdownSection
import io.github.bodyaant.expressivebypass.ui.components.markdown.parseMarkdownIntoSections
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownParserTest {

    @Test
    fun parsesSectionsAndSkipsRemoteImages() {
        val markdown = """
            # Release 1.1.0
            ![banner](https://example.com/banner.png)
            ## Changes
            ### Highlights
            - Added About screen
            > Smooth update flow
            <img src="https://example.com/shot.png" />
            Plain note
        """.trimIndent()

        val sections = parseMarkdownIntoSections(markdown)
        assertEquals(3, sections.size)
        assertEquals(MarkdownSection.Header1("Release 1.1.0"), sections[0])
        assertEquals(
            MarkdownSection.GroupedCard(
                listOf(
                    MarkdownElement.Header2("Changes"),
                    MarkdownElement.Header3("Highlights"),
                    MarkdownElement.ListItem("Added About screen"),
                    MarkdownElement.Quote("Smooth update flow"),
                ),
            ),
            sections[1],
        )
        assertEquals(
            MarkdownSection.GroupedCard(listOf(MarkdownElement.Text("Plain note"))),
            sections[2],
        )
    }

    @Test
    fun parsesInlineFormattingLinksAndIssueNumbers() {
        val parsed = MarkdownParser.parseInlineMarkdown(
            "Fixed **bold** and *italic* with `code` in [notes](https://github.com/bodyaant/Expressive-Bypass) #42 ![x](https://img)",
        )

        assertEquals("Fixed bold and italic with code in notes #42 ", parsed.text)
        val urlAnnotations = parsed.getStringAnnotations("URL", 0, parsed.length)
        assertEquals(1, urlAnnotations.size)
        assertEquals("https://github.com/bodyaant/Expressive-Bypass", urlAnnotations[0].item)
        assertEquals("notes", parsed.text.substring(urlAnnotations[0].start, urlAnnotations[0].end))
        assertTrue(parsed.spanStyles.isNotEmpty())
        assertFalse(parsed.text.contains("![x]"))
    }
}
