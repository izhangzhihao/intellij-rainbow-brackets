package com.github.izhangzhihao.rainbow.brackets.lite.indents.provider

import com.github.izhangzhihao.rainbow.brackets.lite.RainbowInfo
import com.github.izhangzhihao.rainbow.brackets.lite.util.endOffset
import com.github.izhangzhihao.rainbow.brackets.lite.util.lineNumber
import com.github.izhangzhihao.rainbow.brackets.lite.util.startOffset
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile

interface IndentGuideProvider {

    fun getRainbowInfo(
        psiFile: PsiFile,
        document: Document,
        textRange: TextRange,
        targetElement: PsiElement? = null
    ): RainbowInfo? {
        val element = targetElement ?: try {
            psiFile.findElementAt(textRange.endOffset)?.parent ?: return null
        } catch (_: Throwable) {
            return null
        }

        val rainbowInfo = RainbowInfo.RAINBOW_INFO_KEY[element] ?: return null
        if (!element.isValid || !checkBoundary(document, element, textRange)) {
            return null
        }

        return rainbowInfo
    }

    fun checkBoundary(document: Document, element: PsiElement, textRange: TextRange): Boolean {
        val elementStartLine = document.lineNumber(element.startOffset) ?: return false
        val highlighterStartLine = document.lineNumber(textRange.startOffset) ?: return false
        if (elementStartLine < highlighterStartLine) {
            return false
        }

        val elementEndLine = document.lineNumber(element.endOffset) ?: return false
        val highlighterEndLine = document.lineNumber(textRange.endOffset) ?: return false
        return elementEndLine == highlighterEndLine
    }

    companion object {
        val DEFAULT: IndentGuideProvider = object : IndentGuideProvider {}
    }
}
