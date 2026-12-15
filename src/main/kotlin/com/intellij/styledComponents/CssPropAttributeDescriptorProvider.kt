package com.intellij.styledComponents

import com.intellij.javascript.web.common.NODE_PACKAGES
import com.intellij.javascript.web.common.NodePackageVersion
import com.intellij.lang.javascript.DialectDetector
import com.intellij.lang.javascript.frameworks.jsx.JSXAttributeDescriptorImpl
import com.intellij.lang.javascript.psi.ecma6.impl.JSLocalImplicitElementImpl
import com.intellij.lang.javascript.psi.types.JSNamedTypeFactory
import com.intellij.lang.javascript.psi.types.JSTypeSource
import com.intellij.polySymbols.context.PolyContext
import com.intellij.polySymbols.context.PolyContextPackage
import com.intellij.psi.xml.XmlTag
import com.intellij.xml.XmlAttributeDescriptor
import com.intellij.xml.XmlAttributeDescriptorsProvider

private val STYLED_COMPONENTS_PACKAGE: PolyContextPackage<NodePackageVersion> = NODE_PACKAGES.pkg("styled-components")

private val JS_STRING_TYPE = JSNamedTypeFactory.createStringPrimitiveType(JSTypeSource.EMPTY)

internal class CssPropAttributeDescriptorProvider : XmlAttributeDescriptorsProvider {
    override fun getAttributeDescriptors(tag: XmlTag?): Array<XmlAttributeDescriptor> {
        if (tag != null && isCssPropSupported(tag)) {
            return arrayOf(createCssPropertyDescriptor(tag))
        }
        return emptyArray()
    }

    override fun getAttributeDescriptor(name: String?, tag: XmlTag?): XmlAttributeDescriptor? {
        if (name == "css" && tag != null && isCssPropSupported(tag)) {
            return createCssPropertyDescriptor(tag)
        }
        return null
    }

    private fun createCssPropertyDescriptor(tag: XmlTag): XmlAttributeDescriptor {
        val implicit = JSLocalImplicitElementImpl("css", JS_STRING_TYPE, tag, null)
        return JSXAttributeDescriptorImpl.create("css", implicit, JS_STRING_TYPE, true)
    }

    /** The `css` prop came in styled-components 4. A hoisted dependency of another package does not turn it on. */
    private fun isCssPropSupported(tag: XmlTag): Boolean {
        if (!DialectDetector.isJSX(tag)) return false
        val version = PolyContext.getPackageVersion(STYLED_COMPONENTS_PACKAGE, tag) ?: return false
        return version.isDirectDependency && version.isAtLeast(4)
    }
}
