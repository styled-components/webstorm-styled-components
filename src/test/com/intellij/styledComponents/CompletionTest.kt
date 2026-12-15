package com.intellij.styledComponents

import com.intellij.application.options.CodeStyle
import com.intellij.codeInsight.lookup.Lookup
import com.intellij.lang.javascript.formatter.JSCodeStyleSettings
import com.intellij.platform.testFramework.junit5.codeInsight.fixture.sharedCodeInsightFixture
import com.intellij.platform.testFramework.junit5.codeInsight.fixture.sharedCodeInsightProjectFixture
import com.intellij.psi.codeStyle.CodeStyleSettingsManager
import com.intellij.testFramework.fixtures.IdeaTestExecutionPolicy
import com.intellij.testFramework.junit5.TestApplication
import com.intellij.testFramework.junit5.fixture.testNameFixture
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@TestApplication
class CompletionTest {
  companion object {
    private val projectFixture = sharedCodeInsightProjectFixture()
  }

  private val myFixture by sharedCodeInsightFixture(projectFixture)
  private val testName by testNameFixture()

  @BeforeEach
  fun setUp() {
    myFixture.testDataPath = IdeaTestExecutionPolicy.getHomePathWithPolicy() + "/plugins/styled-components/testData/completion"
    myFixture.useStyledComponents4()
  }

  @Test
  fun testCompletionAfterInterpolationExpressionInParentheses() {
    myFixture.configureByText("dummy.es6",
                              "const HeroImage = styled(Box)`\n" +
                              "  position: relative;\n" +
                              "  &:after {\n" +
                              "    position: abs\${'out'}te;\n" +
                              "    background-image: url('\${p => p.bgSrc}');" +
                              "    border-radius: 6px;\n" +
                              "    color: <caret>\n" +
                              "  }\n" +
                              "`")
    val lookupElements = myFixture.completeBasic().map { it.lookupString }
    assertThat(lookupElements).contains("red", "blue")
  }

  @Test
  fun testCssPropInJsx() {
    myFixture.configureByText("test.jsx", "<div <caret>/>")
    val lookupElements = myFixture.completeBasic().map { it.lookupString }
    assertThat(lookupElements).contains("css")
  }

  @Test
  fun testCompleteCssPropWithQuotesForJSXAttributeSetting() {
    CodeStyle.doWithTemporarySettings(myFixture.project, CodeStyleSettingsManager.createTestSettings(null), Runnable {
      val jsCodeStyleSettings = CodeStyle.getSettings(myFixture.project).getCustomSettings(JSCodeStyleSettings::class.java)
      jsCodeStyleSettings.JSX_ATTRIBUTE_VALUE = JSCodeStyleSettings.JSXAttributeValuePresentation.TYPE_BASED
      myFixture.configureByText("test.jsx", "<div <caret>/>")
      val cssItem = myFixture.completeBasic().find { it.lookupString == "css" }
      assertNotNull(cssItem, "expected 'css' item")
      myFixture.lookup.currentItem = cssItem
      myFixture.finishLookup(Lookup.NORMAL_SELECT_CHAR)
      myFixture.checkResult("<div css=\"\"/>")
    })
  }

  @Test
  fun testNoCssPropInHtml() {
    myFixture.configureByText("test.html", "<div <caret>/>")
    val lookupElements = myFixture.completeBasic().map { it.lookupString }
    assertThat(lookupElements).doesNotContain("css")
  }

  @Test
  fun testAttrClassNames() {
    myFixture.copyFileToProject("styledComponentsStylesheet.css")
    doTest(arrayListOf("layout", "layout-wide", "layout-narrow"))
  }

  @Test
  fun testAttrClassNamesNestedExpression() {
    myFixture.copyFileToProject("styledComponentsStylesheet.css")
    doTest(arrayListOf("layout-wide", "layout-narrow"))
  }

  @Test
  fun testAttrClassNamesFunc() {
    myFixture.copyFileToProject("styledComponentsStylesheet.css")
    doTest(arrayListOf("col-xs", "col-sm"))
  }

  private fun doTest(expected: Collection<String>, ext: String = ".js") {
    val fileName = "$testName$ext"
    myFixture.configureByFile(fileName)
    val lookupElements = myFixture.completeBasic()?.map { it.lookupString } ?: emptyList()
    assertThat(lookupElements).containsAll(expected)
  }
}
