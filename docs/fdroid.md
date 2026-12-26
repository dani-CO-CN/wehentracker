# F-Droid

F-Droid builds the app from this repository and signs it. It reads the description, icon and screenshots from `fastlane/metadata/android/`.

## New version

1. In `android/app/build.gradle.kts`, raise `versionCode` by 1 and set `versionName`.
2. Add `fastlane/metadata/android/{de-DE,en-US}/changelogs/<versionCode>.txt`.
3. After merging to `main`, tag the commit, e.g. `git tag v1.1 && git push origin v1.1`. F-Droid finds the tag by itself.

## First submission

`docs/io.github.dani_co_cn.wehentracker.yml` is the build recipe for [fdroiddata](https://gitlab.com/fdroid/fdroiddata).

1. Tag the merge commit `v1.0` and put its full hash into the recipe as `commit`.
2. Fork `fdroiddata` publicly on GitLab, create a branch `io.github.dani_co_cn.wehentracker` and add the recipe under `metadata/`.
3. Once the pipeline in the fork is green, open a merge request titled "New app: Wehentracker".
