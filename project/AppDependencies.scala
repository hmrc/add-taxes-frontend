import sbt.*

private object AppDependencies {

  import play.core.PlayVersion
  import play.sbt.PlayImport.*
  
  private val bootstrapVersion = "10.10.0"
  private lazy val logbackVersion  = "1.6.8"
  private val hmrcMongoPlayVersion = "2.15.0"

  val compile: Seq[ModuleID] = Seq(
    ws,
    "uk.gov.hmrc"                   %% "bootstrap-frontend-play-30"     % bootstrapVersion,
    "uk.gov.hmrc.mongo"             %% "hmrc-mongo-play-30"             % hmrcMongoPlayVersion,
    "uk.gov.hmrc"                   %% "http-caching-client-play-30"    % "11.2.0",
    "uk.gov.hmrc"                   %% "play-frontend-hmrc-play-30"     % "13.17.0",
    "com.fasterxml.jackson.module"  %% "jackson-module-scala"           % "2.22.4",
    "uk.gov.hmrc"                   %% "play-conditional-form-mapping-play-30" % "3.5.0"
  )

  abstract class TestDependencies(scope: String) {
    lazy val test: Seq[ModuleID] = Seq(
      "org.scalatestplus.play"     %% "scalatestplus-play"     % "7.0.1"             % scope,
      "org.playframework"          %% "play-test"              % PlayVersion.current % scope,
      "com.vladsch.flexmark"       %  "flexmark-all"           % "0.64.8"            % scope,
      "org.jsoup"                  % "jsoup"                   % "1.17.2"            % scope,
      "uk.gov.hmrc"                %% "bootstrap-test-play-30" % bootstrapVersion    % scope,
      "org.scalacheck"             %% "scalacheck"             % "1.17.0"            % scope,
      "org.scalatestplus"          %% "mockito-3-12"           % "3.2.10.0"          % scope,
      "org.wiremock"               % "wiremock"                % "3.4.0"             % scope,
      "org.mockito"                % "mockito-core"            % "5.10.0"            % scope,
    )
  }

  // Temporary overrides to address CVE-2026-19880/CVE-2026-104721/
  //CVE-2026-10532
  //CVE-2026-9828
  // Remove once Play/Bootstrap includes patched Logback dependencies.
  val overrides: Seq[ModuleID] = Seq(
    "ch.qos.logback" % "logback-classic" % logbackVersion,
    "ch.qos.logback" % "logback-core"    % logbackVersion,
    "com.rabbitmq"   % "amqp-client"     % "5.38.0"   // CVE-2026-106122/CVE-2026-106121/XRAY-1167491
  )

  object Test extends TestDependencies("test")

  object ItTest extends TestDependencies("it")

  def apply(): Seq[ModuleID] = compile ++ Test.test ++ ItTest.test
}
