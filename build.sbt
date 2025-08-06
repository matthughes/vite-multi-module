import sbt._
import sbt.Keys._
import org.scalajs.linker.interface.ModuleSplitStyle

ThisBuild / scalaVersion     := "3.3.1"
ThisBuild / version          := "0.1.0"
ThisBuild / organization     := "com.example"
ThisBuild / sbtVersion       := "1.10.0"

lazy val common = crossProject(JSPlatform, JVMPlatform)
  .in(file("common"))
  .settings(
    name := "common"
  )

lazy val client = (project in file("client"))
  .enablePlugins(ScalaJSPlugin)
  .settings(
    name := "client",
    scalaJSUseMainModuleInitializer := true,
    // Tell Scala.js that this is an application with a main method
    scalaJSUseMainModuleInitializer := true,

    /* Configure Scala.js to emit modules in the optimal way to
     * connect to Vite's incremental reload.
     * - emit ECMAScript modules
     * - emit as many small modules as possible for classes in the "livechart" package
     * - emit as few (large) modules as possible for all other classes
     *   (in particular, for the standard library)
     */
    scalaJSLinkerConfig ~= {
      _.withModuleKind(ModuleKind.ESModule)
        .withModuleSplitStyle(
          ModuleSplitStyle.SmallModulesFor(List("livechart")))
    },

    /* Depend on the scalajs-dom library.
     * It provides static types for the browser DOM APIs.
     */
    libraryDependencies += "org.scala-js" %%% "scalajs-dom" % "2.8.0"
    // Compile / fastOptJS / scalaJSLinkerOutputDirectory := baseDirectory.value / "dist"
  )
  .dependsOn(common.js)

lazy val server = (project in file("server"))
  .settings(
    name := "server",
    libraryDependencies ++= Seq(
      // Add server dependencies here
    )
  )
  .dependsOn(common.jvm)

lazy val root = (project in file(".")).aggregate(common.jvm, common.js, client, server)
