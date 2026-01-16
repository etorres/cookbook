ThisBuild / organization := "es.eriktorr"
ThisBuild / version := "1.0.0"
ThisBuild / idePackagePrefix := Some("es.eriktorr")
Global / excludeLintKeys += idePackagePrefix

ThisBuild / scalaVersion := "3.8.0"

ThisBuild / semanticdbEnabled := true
ThisBuild / javacOptions ++= Seq("-source", "25", "-target", "25")

Global / cancelable := true
Global / fork := true
Global / onChangedBuildSource := ReloadOnSourceChanges

addCommandAlias(
  "check",
  "; undeclaredCompileDependenciesTest; unusedCompileDependenciesTest; scalafixAll; scalafmtSbtCheck; scalafmtCheckAll",
)

lazy val warts = Warts.unsafe.filter(x => !Set(Wart.Any, Wart.DefaultArguments).contains(x))

lazy val withBaseSettings: Project => Project =
  _.settings(
    Compile / doc / sources := Seq(),
    publish := {},
    publishLocal := {},
    tpolecatDevModeOptions ++= Set(
      org.typelevel.scalacoptions.ScalacOptions
        .other("-java-output-version", List("25"), _ => true),
      org.typelevel.scalacoptions.ScalacOptions.other("-Werror", Nil, _ => true),
      org.typelevel.scalacoptions.ScalacOptions.warnOption("safe-init"),
      org.typelevel.scalacoptions.ScalacOptions.privateOption("explicit-nulls"),
    ),
    tpolecatExcludeOptions ++= Set(
      org.typelevel.scalacoptions.ScalacOptions.fatalWarnings,
    ),
    Compile / compile / wartremoverErrors ++= warts,
    Test / compile / wartremoverErrors ++= warts,
    libraryDependencies ++= Seq(
      "com.github.jatcwang" %% "difflicious-scalatest" % "0.4.4" % Test,
      "org.scalactic" %% "scalactic" % "3.2.19" % Test,
      "org.scalacheck" %% "scalacheck" % "1.19.0" % Test,
      "org.scalatest" %% "scalatest" % "3.2.19" % Test,
      "org.scalatestplus" %% "scalacheck-1-18" % "3.2.19.0" % Test,
      "org.typelevel" %% "discipline-scalatest" % "2.3.0" % Test,
    ),
    Test / envVars := Map(
      "SBT_TEST_ENV_VARS" -> "true",
    ),
    Test / logBuffered := false,
  )

lazy val withCats: Project => Project =
  withBaseSettings.compose(
    _.settings(
      libraryDependencies ++= Seq(
        "io.chrisdavenport" %% "cats-scalacheck" % "0.3.2" % Test,
        "org.typelevel" %% "cats-collections-core" % "0.9.10",
        "org.typelevel" %% "cats-core" % "2.13.0",
        "org.typelevel" %% "cats-kernel" % "2.13.0",
        "org.typelevel" %% "kittens" % "3.5.0",
      ),
    ),
  )

lazy val root = (project in file("."))
  .configure(withCats)
  .settings(
    name := "cookbook",
    libraryDependencies ++= Seq(
      "io.circe" %% "circe-core" % "0.14.15",
      "io.circe" %% "circe-parser" % "0.14.15" % Test,
      "io.circe" %% "circe-testing" % "0.14.15" % Test,
      "org.tpolecat" %% "typename" % "1.1.0" % Test,
    ),
  )
