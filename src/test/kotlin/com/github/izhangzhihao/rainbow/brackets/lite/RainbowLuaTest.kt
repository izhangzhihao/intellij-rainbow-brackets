package com.github.izhangzhihao.rainbow.brackets.lite

import com.intellij.ide.plugins.PluginManagerCore
import com.intellij.openapi.extensions.PluginId
import com.intellij.psi.PsiDocumentManager
import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase
import com.tang.intellij.lua.lang.LuaFileType
import io.kotest.matchers.shouldBe
import org.intellij.lang.annotations.Language

class RainbowLuaTest : LightJavaCodeInsightFixtureTestCase() {

    fun testLuaPluginEnabled() {
        assertTrue(PluginManagerCore.getPlugin(PluginId.getId("com.tang"))?.isEnabled!!)
    }

    fun testBasicBracketsInLua() {
        @Language("Lua") val code = """
            local t = {
                a = { 1, 2, (3 + 4) },
                b = { [1] = { "x" } }
            }
        """.trimIndent()
        myFixture.configureByText(LuaFileType.INSTANCE, code)
        PsiDocumentManager.getInstance(project).commitAllDocuments()
        val doHighlighting = myFixture.doHighlighting()
        assertFalse(doHighlighting.isEmpty())

        doHighlighting
            .filter { brackets.contains(it.text.toChar()) }
            .filterNot { it?.forcedTextAttributesKey?.defaultAttributes == null }
            .map { it.forcedTextAttributesKey.defaultAttributes.foregroundColor }
            .toTypedArray()
            .shouldBe(
                arrayOf(
                    squigglyLevel(0),
                    squigglyLevel(1),
                    roundLevel(2),
                    roundLevel(2),
                    squigglyLevel(1),
                    squigglyLevel(1),
                    squareLevel(2),
                    squareLevel(2),
                    squigglyLevel(3),
                    squigglyLevel(3),
                    squigglyLevel(1),
                    squigglyLevel(0)
                )
            )
    }

    fun testFunctionAndBlockKeywordsInLua() {
        @Language("Lua") val code = """
            function foo(a, b)
                if a then
                    for i = 1, 10 do
                        while b do
                            repeat
                                local fn = function()
                                    return i
                                end
                            until false
                        end
                    end
                elseif b then
                    print(1)
                else
                    print(2)
                end
            end
        """.trimIndent()
        myFixture.configureByText(LuaFileType.INSTANCE, code)
        PsiDocumentManager.getInstance(project).commitAllDocuments()
        val doHighlighting = myFixture.doHighlighting()
        assertFalse(doHighlighting.isEmpty())

        val blockKeywords = setOf("function", "if", "then", "elseif", "else", "for", "while", "do", "repeat", "until", "end")
        doHighlighting
            .filter { blockKeywords.contains(it.text) }
            .filterNot { it?.forcedTextAttributesKey?.defaultAttributes == null }
            .map { it.text to it.forcedTextAttributesKey.defaultAttributes.foregroundColor }
            .shouldBe(
                listOf(
                    "function" to roundLevel(0),
                    "then" to roundLevel(1),
                    "do" to roundLevel(2),
                    "do" to roundLevel(3),
                    "repeat" to roundLevel(4),
                    "function" to roundLevel(0),
                    "end" to roundLevel(0),
                    "until" to roundLevel(4),
                    "end" to roundLevel(3),
                    "end" to roundLevel(2),
                    "then" to roundLevel(1),
                    "end" to roundLevel(1),
                    "end" to roundLevel(0)
                )
            )
    }
}
