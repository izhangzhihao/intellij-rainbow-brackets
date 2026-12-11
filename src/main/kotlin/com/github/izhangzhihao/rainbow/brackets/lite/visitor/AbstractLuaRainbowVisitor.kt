package com.github.izhangzhihao.rainbow.brackets.lite.visitor

import com.github.izhangzhihao.rainbow.brackets.lite.braceTypeSet
import com.intellij.lang.Language
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.impl.source.tree.LeafPsiElement
import com.intellij.psi.tree.IElementType

abstract class AbstractLuaRainbowVisitor : RainbowHighlightVisitor() {

    protected abstract val functionToken: IElementType
    protected abstract val endToken: IElementType

    protected abstract fun isLuaLanguage(language: Language): Boolean
    protected abstract fun isFuncBody(element: PsiElement): Boolean

    override fun suitableForFile(file: PsiFile): Boolean =
        super.suitableForFile(file) &&
                (isLuaLanguage(file.language) ||
                        file.viewProvider.allFiles.any { isLuaLanguage(it.language) })

    override fun visit(element: PsiElement) {
        val leaf = element as? LeafPsiElement ?: return
        when (leaf.elementType) {
            functionToken -> {
                val funcNode = leaf.parent ?: return
                val funcBody = findFuncBody(funcNode) ?: return
                val endLeaf = funcBody.lastChild as? LeafPsiElement ?: return
                if (endLeaf.elementType != endToken) return
                val level = getBracketLevel(funcNode)
                if (level >= 0) {
                    leaf.setHighlightInfo(funcNode, level, leaf, null)
                }
            }

            endToken -> {
                val funcBody = leaf.parent ?: return
                if (!isFuncBody(funcBody) || funcBody.lastChild !== leaf) return
                val funcNode = funcBody.parent ?: return
                if (!hasChildOfType(funcNode, functionToken)) return
                val level = getBracketLevel(funcNode)
                if (level >= 0) {
                    leaf.setHighlightInfo(funcNode, level, null, leaf)
                }
            }
        }
    }

    private fun findFuncBody(funcNode: PsiElement): PsiElement? {
        var child = funcNode.lastChild
        while (child != null) {
            if (isFuncBody(child)) return child
            child = child.prevSibling
        }
        return null
    }

    private fun hasChildOfType(parent: PsiElement, type: IElementType): Boolean {
        var child = parent.firstChild
        while (child != null) {
            if (child is LeafPsiElement && child.elementType == type) return true
            child = child.nextSibling
        }
        return false
    }

    private fun getBracketLevel(blockNode: PsiElement): Int =
        iterateParents(blockNode.parent, 0)

    private tailrec fun iterateParents(element: PsiElement?, count: Int): Int {
        if (element == null || element is PsiFile) {
            return count
        }

        val nextCount = if (element.hasBrackets()) count + 1 else count
        return iterateParents(element.parent, nextCount)
    }

    private fun PsiElement.hasBrackets(): Boolean {
        if (this is LeafPsiElement) return false
        val braceTypes = language.braceTypeSet
        if (braceTypes.isEmpty()) return false

        var findLeft = false
        var findRight = false
        var left: PsiElement? = firstChild
        var right: PsiElement? = lastChild
        while (left != right && (!findLeft || !findRight)) {
            val needBreak = left == null || left.nextSibling == right

            if (left is LeafPsiElement && braceTypes.contains(left.elementType)) {
                findLeft = true
            } else {
                left = left?.nextSibling
            }
            if (right is LeafPsiElement && braceTypes.contains(right.elementType)) {
                findRight = true
            } else {
                right = right?.prevSibling
            }

            if (needBreak) break
        }
        return findLeft && findRight
    }
}
