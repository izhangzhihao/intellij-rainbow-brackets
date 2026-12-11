package com.github.izhangzhihao.rainbow.brackets.lite.visitor

import com.intellij.codeInsight.daemon.impl.HighlightVisitor
import com.intellij.lang.Language
import com.intellij.psi.PsiElement
import com.intellij.psi.tree.IElementType
import com.tang.intellij.lua.lang.LuaLanguage
import com.tang.intellij.lua.psi.LuaFuncBody
import com.tang.intellij.lua.psi.LuaTypes

class EmmyLuaRainbowVisitor : AbstractLuaRainbowVisitor() {

    override val functionToken: IElementType = LuaTypes.FUNCTION
    override val endToken: IElementType = LuaTypes.END

    override fun isLuaLanguage(language: Language): Boolean = language == LuaLanguage.INSTANCE

    override fun isFuncBody(element: PsiElement): Boolean = element is LuaFuncBody

    override fun clone(): HighlightVisitor = EmmyLuaRainbowVisitor()
}
