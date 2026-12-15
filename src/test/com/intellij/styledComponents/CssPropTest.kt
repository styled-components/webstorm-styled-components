// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.styledComponents

import com.intellij.openapi.application.runReadActionBlocking
import com.intellij.platform.testFramework.junit5.codeInsight.fixture.sharedCodeInsightFixture
import com.intellij.platform.testFramework.junit5.codeInsight.fixture.sharedCodeInsightProjectFixture
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.xml.XmlTag
import com.intellij.testFramework.junit5.TestApplication
import com.intellij.xml.XmlAttributeDescriptor
import com.intellij.xml.XmlAttributeDescriptorsProvider
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

@TestApplication
class CssPropTest {
  companion object {
    private val projectFixture = sharedCodeInsightProjectFixture()
  }

  private val myFixture by sharedCodeInsightFixture(projectFixture)

  @Test
  fun testCssPropInStyledComponents4() {
    assertNotNull(findCssPropDescriptor("v4", "4.0.0"))
  }

  @Test
  fun testNoCssPropInStyledComponents3() {
    assertNull(findCssPropDescriptor("v3", "3.4.0"))
  }

  @Test
  fun testNoCssPropWithoutStyledComponents() {
    assertNull(findCssPropDescriptor("none", null))
  }

  private fun findCssPropDescriptor(dir: String, version: String?): XmlAttributeDescriptor? {
    if (version != null) {
      myFixture.addFileToProject("$dir/.ws-context", """{"node-packages:styled-components": "$version"}""")
    }
    val file = myFixture.addFileToProject("$dir/test.jsx", "<div/>")
    return runReadActionBlocking {
      val tag = PsiTreeUtil.findChildOfType(file, XmlTag::class.java)!!
      XmlAttributeDescriptorsProvider.EP_NAME.extensionList.firstNotNullOfOrNull { it.getAttributeDescriptor("css", tag) }
    }
  }
}
