package com.github.izhangzhihao.rainbow.brackets.provider

import com.intellij.lang.BracePair
import com.intellij.psi.tree.IElementType

class JetBrainsLuaBracePairProvider : BracePairProvider {

    override fun pairs(): List<BracePair> = pairsList

    private companion object {
        private val tokenTypesClass = Class.forName("com.intellij.lua.psi.LuaTokenTypes")

        private fun token(name: String): IElementType =
            tokenTypesClass.getField(name).get(null) as IElementType

        private val doToken = token("DO")
        private val endToken = token("END")
        private val thenToken = token("THEN")
        private val repeatToken = token("REPEAT")
        private val untilToken = token("UNTIL")

        val pairsList: List<BracePair> = listOf(
            BracePair(doToken, endToken, true),
            BracePair(thenToken, endToken, true),
            BracePair(repeatToken, untilToken, true)
        )
    }
}
