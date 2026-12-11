package com.github.izhangzhihao.rainbow.brackets.provider

import com.intellij.lang.BracePair
import com.tang.intellij.lua.psi.LuaTypes

class EmmyLuaBracePairProvider : BracePairProvider {
    override fun pairs(): List<BracePair> = listOf(
        BracePair(LuaTypes.THEN, LuaTypes.END, true)
    )

    override fun blackList(): List<BracePair> = listOf(
        BracePair(LuaTypes.FUNCTION, LuaTypes.END, true),
        BracePair(LuaTypes.IF, LuaTypes.END, true)
    )
}
