package com.caseymcguiredotcom.views

import kotlinx.html.link

class LibraryPage : RenderablePage {
  override fun render(): String {
    return ReactPage("library", "Library")
      .customHead {
        link {
          rel = "stylesheet"
          href = "https://fonts.googleapis.com/css2?family=Inter:wght@400;700&display=swap"
        }
        link {
          rel = "stylesheet"
          href = "/bundles/library.css"
        }
      }
      .render()
  }
}
