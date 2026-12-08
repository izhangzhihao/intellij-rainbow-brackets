package com.github.izhangzhihao.rainbow.brackets.lite.indents.provider

import com.github.izhangzhihao.rainbow.brackets.lite.RainbowInfo
import com.github.izhangzhihao.rainbow.brackets.lite.util.endOffset
import com.github.izhangzhihao.rainbow.brackets.lite.util.lineNumber
import com.github.izhangzhihao.rainbow.brackets.lite.util.startOffset
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.util.text.CharArrayUtil

class LuaIndentGuideProvider : IndentGuideProvider {

    override fun getRainbowInfo(
        psiFile: PsiFile,
        document: Document,
        textRange: TextRange,
        targetElement: PsiElement?
    ): RainbowInfo? {
        val shiftedOffset = CharArrayUtil.shiftForward(document.charsSequence, textRange.endOffset, " \t")
        val leafParent = psiFile.findElementAt(shiftedOffset)?.parent ?: return null

        val (element, rainbowInfo) = findRainbowInfo(leafParent) ?: return null
        if (!element.isValid || !checkBoundary(document, element, textRange)) {
            return null
        }
        return rainbowInfo
    }

    override fun checkBoundary(document: Document, element: PsiElement, textRange: TextRange): Boolean {
        val elementStartLine = document.lineNumber(element.startOffset) ?: return false
        val elementEndLine = document.lineNumber(element.endOffset) ?: return false
        val highlighterStartLine = document.lineNumber(textRange.startOffset) ?: return false
        val highlighterEndLine = document.lineNumber(textRange.endOffset) ?: return false

        return highlighterStartLine in elementStartLine..elementEndLine &&
                highlighterEndLine in elementStartLine..elementEndLine
    }

    private fun findRainbowInfo(startElement: PsiElement): Pair<PsiElement, RainbowInfo>? {
        val direct = RainbowInfo.RAINBOW_INFO_KEY[startElement]
        if (direct != null) {
            return startElement to direct
        }
        val parent = startElement.parent ?: return null
        val parentInfo = RainbowInfo.RAINBOW_INFO_KEY[parent] ?: return null
        return parent to parentInfo
    }
}
