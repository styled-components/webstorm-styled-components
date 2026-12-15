// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.styledComponents

import com.intellij.testFramework.fixtures.CodeInsightTestFixture

/**
 * Sets the styled-components version of the project root to 4, which adds the `css` prop.
 * A `.ws-context` file sets it, because a `package.json` with a package that is not installed changes the JS resolve of the tests.
 */
internal fun CodeInsightTestFixture.useStyledComponents4() {
  addFileToProject(".ws-context", """{"node-packages:styled-components": "4.0.0"}""")
}
