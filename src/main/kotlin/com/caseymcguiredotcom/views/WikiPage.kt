package com.caseymcguiredotcom.views

import com.sparouting.contract.SinglePageApplicationConfig
import kotlinx.html.link
import kotlinx.html.style
import kotlinx.html.unsafe

class WikiPage(private val config: SinglePageApplicationConfig) : RenderablePage {
  override fun render(): String {
    return ReactPage(config.bundleName, config.name)
      .importMapInputs(
        ImportMapInput("highlight.js", "https://esm.sh/highlight.js@11.12.0"),
        ImportMapInput("sanitize-html", "https://esm.sh/sanitize-html@2.18.2")
      )
      .customHead {
        link {
          rel = "stylesheet"
          href = "/assets/stylesheets/markdown.css"
        }
        link(
          rel = "stylesheet",
          href = "https://cdn.jsdelivr.net/npm/charter-webfont@4.1.0/charter.css"
        )
        link {
          rel = "stylesheet"
          href = "/assets/stylesheets/github.min.css"
        }
        style {
          unsafe {
            raw(
              """
                body {
                  font-family: "Charter", "Bitstream Charter", system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI",
                               "Roboto", "Oxygen", "Ubuntu", "Cantarell", "Fira Sans",
                               "Droid Sans", "Helvetica Neue", sans-serif;
                  
                }
                
                a, a:hover, a:visited, a:active {
                    color: inherit;
                }
              """.trimIndent()
            )
          }
        }
      }.render()
  }
}
