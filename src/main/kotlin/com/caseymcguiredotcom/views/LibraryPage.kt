package com.caseymcguiredotcom.views

import kotlinx.html.link

class LibraryPage : RenderablePage {
  override fun render(): String {
    return ReactPage("library", "Library")
      .importMapInputs(
        ImportMapInput("highlight.js", "https://esm.sh/highlight.js@11.12.0"),
        ImportMapInput("sanitize-html", "https://esm.sh/sanitize-html@2.18.2"),
      )
      .customHead {
        link {
          rel = "stylesheet"
          href = "/assets/stylesheets/chat-message.css"
        }
        link {
          rel = "stylesheet"
          href = "/assets/stylesheets/github.min.css"
        }
        link {
          rel = "stylesheet"
          href = "https://fonts.googleapis.com/css2?family=Inter:wght@400;700&family=Noto+Sans:wght@400;700&display=swap"
        }
        link {
          rel = "stylesheet"
          href = "/bundles/library.css"
        }
      }
      .render()
  }
}
