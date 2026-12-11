package com.github.izhangzhihao.rainbow.brackets.lite.indents.provider

import com.github.izhangzhihao.rainbow.brackets.lite.RainbowInfo
import com.github.izhangzhihao.rainbow.brackets.lite.util.*
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.Condition
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.xml.XmlFile
import com.intellij.psi.xml.XmlTag
import com.intellij.psi.xml.XmlToken
import com.intellij.psi.xml.XmlTokenType

class XmlIndentGuideProvider : IndentGuideProvider {

    override fun getRainbowInfo(
        psiFile: PsiFile,
        document: Document,
        textRange: TextRange,
        targetElement: PsiElement?
    ): RainbowInfo? {
        var element = targetElement ?: try {
            psiFile.findElementAt(textRange.endOffset)?.parent ?: return null
        } catch (_: Throwable) {
            return null
        }

        var rainbowInfo = RainbowInfo.RAINBOW_INFO_KEY[element]
        if (rainbowInfo == null && psiFile is XmlFile && element !is XmlTag) {
            element = PsiTreeUtil.findFirstParent(element, true, xmlTagCondition) ?: return null
            rainbowInfo = RainbowInfo.RAINBOW_INFO_KEY[element] ?: return null
        }

        if (!element.isValid || !checkBoundary(document, element, textRange)) {
            return null
        }

        return rainbowInfo
    }

    override fun checkBoundary(document: Document, element: PsiElement, textRange: TextRange): Boolean {
        if (element !is XmlTag) {
            return super.checkBoundary(document, element, textRange)
        }

        val elementStartLine = document.lineNumber(element.startOffset) ?: return false
        val highlighterStartLine = document.lineNumber(textRange.startOffset) ?: return false
        val xmlStartTagEndLine = element.getStartTagEndLineNumber(document)
        val xmlEndTagStartLine = element.getEndTagStartLineNumber(document)

        val isValidStartBoundary = highlighterStartLine == elementStartLine ||
                highlighterStartLine == xmlStartTagEndLine ||
                highlighterStartLine == xmlEndTagStartLine
        if (!isValidStartBoundary) {
            return false
        }

        val elementEndLine = document.lineNumber(element.endOffset) ?: return false
        val highlighterEndLine = document.lineNumber(textRange.endOffset) ?: return false
        return highlighterEndLine == elementEndLine ||
                highlighterEndLine == xmlStartTagEndLine ||
                highlighterEndLine == xmlEndTagStartLine
    }

    private val xmlTagCondition = Condition<PsiElement> { it is XmlTag }

    private val xmlEndTagStartCondition: (PsiElement) -> Boolean = { element ->
        element is XmlToken && element.tokenType == XmlTokenType.XML_END_TAG_START
    }

    private val xmlTagEndCondition: (PsiElement) -> Boolean = { element ->
        element is XmlToken && element.tokenType == XmlTokenType.XML_TAG_END
    }

    private fun XmlTag.getStartTagEndLineNumber(document: Document): Int? =
        firstChild?.findNextSibling(xmlTagEndCondition)?.let { document.lineNumber(it.startOffset) }

    private fun XmlTag.getEndTagStartLineNumber(document: Document): Int? =
        lastChild?.findPrevSibling(xmlEndTagStartCondition)?.let { document.lineNumber(it.startOffset) }

}
