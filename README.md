# Midrow patches

This branch holds the files that [Midrow](https://github.com/airkt/airkt-samples/tree/main/midrow) downloads to update itself. GitHub Pages serves them.

`midrow/<build>/manifest` names the current patch for one build of the app and carries a signature. The app refuses a file that was changed or signed with another key.

Do not edit these files by hand: a changed manifest no longer matches its signature.
