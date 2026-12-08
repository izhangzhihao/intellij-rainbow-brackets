package com.github.izhangzhihao.rainbow.brackets.lite.visitor

import com.intellij.codeInsight.daemon.impl.HighlightVisitor
import com.intellij.lang.Language
import com.intellij.psi.PsiElement
import com.intellij.psi.tree.IElementType

class JetBrainsLuaRainbowVisitor : AbstractLuaRainbowVisitor() {

    override val functionToken: IElementType get() = Util.functionToken
    override val endToken: IElementType get() = Util.endToken

    override fun isLuaLanguage(language: Language): Boolean = language.id == "Lua"

    override fun isFuncBody(element: PsiElement): Boolean = element.node?.elementType === Util.funcBodyType

    override fun clone(): HighlightVisitor = JetBrainsLuaRainbowVisitor()

    object Util {
        private val tokenTypesClass = Class.forName("com.intellij.lua.psi.LuaTokenTypes")
        private val elementTypesClass = Class.forName("com.intellij.lua.psi.LuaElementTypes")

        val functionToken: IElementType = tokenTypesClass.getField("FUNCTION").get(null) as IElementType
        val endToken: IElementType = tokenTypesClass.getField("END").get(null) as IElementType
        val funcBodyType: IElementType = elementTypesClass.getField("FUNC_BODY").get(null) as IElementType
    }
}
