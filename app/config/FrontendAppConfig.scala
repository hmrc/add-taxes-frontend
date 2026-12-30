/*
 * Copyright 2024 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package config

import com.google.inject.{Inject, Singleton}
import com.typesafe.config.{ConfigList, ConfigRenderOptions}
import controllers.routes
import models.VatThreshold
import play.api.Configuration
import play.api.i18n.Lang
import play.api.libs.json.Json
import play.api.mvc.{Call, Request}
import uk.gov.hmrc.hmrcfrontend.views.viewmodels.language.{Cy, En, Language}
import uk.gov.hmrc.play.bootstrap.config.ServicesConfig
import uk.gov.hmrc.play.language.LanguageUtils
import utils.{Enrolments, ForgottenOptions, PortalUrlBuilder}

import java.time.LocalDateTime

@Singleton
class FrontendAppConfig @Inject() (val config: ServicesConfig, val conf: Configuration, val languageUtils: LanguageUtils)
    extends PortalUrlBuilder
    with FeatureToggles {

  private lazy val contactHost             = config.getString("contact-frontend.host")
  private val contactFormServiceIdentifier = "addtaxesfrontend"

  private lazy val enrolmentManagementFrontendHost: String = config.getString("enrolment-management-frontend.host")
  lazy val lostCredentialsFrontendHost: String             = config.getString("lost-credentials-frontend.host")
  private lazy val fulfilmentHouseHost: String             = config.getString("urls.fulfilment-house.host")
  lazy val fulfilmentHouse: String                         = fulfilmentHouseHost + config.getString("urls.fulfilment-house.schemeIntegration")

  private lazy val ECLHost: String = config.getString("urls.ECL-Handoff.host")
  lazy val eclHandOff: String      = ECLHost + config.getString("urls.ECL-Handoff.url")

  private lazy val saoHost: String = config.getString("urls.DSAO-Handoff.host")
  lazy val saoHandOff: String      = saoHost + config.getString("urls.DSAO-Handoff.url")

  private lazy val sttHost: String = config.getString("urls.STT-Handoff.host")
  lazy val sttHandOff: String      = sttHost + config.getString("urls.STT-Handoff.url")

  private lazy val podsHost: String = config.getString("urls.manage-pensions-frontend.host")
  lazy val pods: String             = podsHost + config.getString("urls.manage-pensions-frontend.schemesOverview")

  lazy val vapingDutyHandOff: String = addTaxesEnvHost + config.getString("urls.vaping-duty.handoff")
  lazy val cclHandOff: String = getBusinessAccountUrl("ccl-handoff")

  lazy val analyticsToken: String         = config.getString(s"google-analytics.token")
  lazy val analyticsHost: String          = config.getString(s"google-analytics.host")
  lazy val ssoUrl: String                 = portalHost + config.getString(s"urls.external.portal.sso")
  lazy val reportAProblemPartialUrl       = s"$contactHost/contact/problem_reports_ajax?service=$contactFormServiceIdentifier"
  lazy val reportAProblemNonJSUrl         = s"$contactHost/contact/problem_reports_nonjs?service=$contactFormServiceIdentifier"
  lazy val betaFeedbackUrl                = s"$contactHost/contact/beta-feedback"
  lazy val betaFeedbackUnauthenticatedUrl = s"$contactHost/contact/beta-feedback-unauthenticated"
  lazy val chiefOperationsEmail: String   = config.getString("chief.operations.email")
  lazy val appName: String                = config.getString("appName")

  lazy val authUrl: String = config.baseUrl("auth")

  lazy val vatSubscriptionUrl: String             = config.baseUrl("vat-subscription")
  private lazy val basGatewayFrontendHost: String = config.getString("urls.bas-gateway-frontend.host")
  private lazy val basGatewayCredRecovery: String = config.getString("urls.bas-gateway-frontend.credRecovery")
  lazy val btaUrl: String                         = config.baseUrl("business-tax-account")
  lazy val postcodeValidLength: Int               = config.getInt(s"valid-known-facts-lengths.validationMaxLengthPostcode")
  lazy val validationMinLengthNINO: Int           = config.getInt(s"valid-known-facts-lengths.validationMinLengthNINO")
  lazy val validationMaxLengthNINO: Int           = config.getInt(s"valid-known-facts-lengths.validationMaxLengthNINO")

  private lazy val adrFrontendHost: String = config.getString("urls.ADR-Handoff.host")
  lazy val getAdrUrl: String               = adrFrontendHost + config.getString("urls.ADR-Handoff.url")

  private lazy val stampDutyEnrollmentHost = config.getString("stamp-duty-land-tax-enrolment-frontend.host")

  def getStampDutyUrl(key: String): String = stampDutyEnrollmentHost + config.getString(s"stamp-duty-land-tax-enrolment-frontend.$key")

  private lazy val businessAccountHost = config.getString("urls.business-account.host")
  private lazy val pillar2Host         = config.getString("urls.pillar2.host")

  private lazy val tarHost = config.getString("tax-account-router-frontend.host")

  private lazy val signoutBtaLinkWithContinue = config.getString("urls.business-account.signoutContinueUrl")
  private lazy val signoutToOrgHost           = config.getString("add-taxes-sign-out.host")

  def addTaxesSignoutThenContinueTo(continueUrl: String): String = businessAccountHost + signoutBtaLinkWithContinue + addTaxesEnvHost + continueUrl
  def addTaxesSignoutToOrg(key: String): String =
    businessAccountHost + signoutBtaLinkWithContinue + signoutToOrgHost + config.getString(s"urls.business-account.$key")
  def getBusinessAccountUrl(key: String): String       = businessAccountHost + config.getString(s"urls.business-account.$key")
  def getAWRSRegistrationCheckUrl(key: String): String = awrsFrontendHost + config.getString(s"urls.awrs-frontend.$key")

  lazy val signOutRedirectToOrgRegistration: String = signoutToOrgHost + config.getString(s"urls.business-account.signoutToOrganisationCreation")

  lazy val pillar2Url: String = pillar2Host + config.getString("urls.pillar2.pillar2Link")

  def getTarUrl: String = tarHost + config.getString(s"tax-account-router-frontend.url")

  def getIFormUrl(key: String): String = config.getString(s"urls.iForms-url.$key")

  private lazy val govUKHost = config.getString("urls.govuk.host")

  def getGovUKUrl(key: String): String = govUKHost + config.getString(s"urls.govuk.$key")

  val reportTechProb: String = config.getString("urls.reportTechProb")

  private lazy val ggRegistrationHost = config.getString("government-gateway-registration-frontend.host")

  def getGGRegistrationUrl(key: String): String = ggRegistrationHost + config.getString(s"government-gateway-registration-frontend.$key")

  private lazy val govIMHost = config.getString("urls.govim.host")

  def getGovIMUrl(key: String): String = govIMHost + config.getString(s"urls.govim.$key")

  lazy val loginUrl: String         = config.getString("urls.login")
  lazy val loginContinueUrl: String = config.getString("urls.loginContinue")

  lazy val languageTranslationEnabled: Boolean = config.getBoolean("microservice.services.features.welsh-translation")

  def languageMap: Map[String, Lang] = Map("english" -> Lang("en"), "cymraeg" -> Lang("cy"))

  val routeToSwitchLanguage: String => Call = (lang: String) => routes.LanguageSwitchController.switchToLanguage(lang)

  private lazy val portalHost = config.getString(s"urls.external.portal.host")

  def getPortalUrl(key: String, args: String*)(implicit request: Request[_]): String =
    appendLanguage(portalHost + config.getString(s"urls.external.portal.$key")).format(args: _*)

  private lazy val hmceHost: String = config.getString(s"urls.external.hmce.host")

  def getHmceURL(key: String): String = hmceHost + config.getString(s"urls.external.hmce.$key")

  private lazy val customsHost: String = config.getString("urls.external.customs.host")

  def getCustomsUrl(key: String): String = customsHost + config.getString(s"urls.external.customs.$key")

  private lazy val eoriCommonComponentFrontendHost: String = config.getString(s"eori-common-component-frontend.host")

  def getEoriCommonComponentURL(key: String): String = eoriCommonComponentFrontendHost + config.getString(s"eori-common-component-frontend.$key")

  private lazy val publishedAssets: String = config.getString(s"urls.external.assets.host")

  def getPublishedAssetsUrl(key: String): String = publishedAssets + config.getString(s"urls.external.assets.$key")

  lazy val eiUrl: String = config.getString("urls.external.ei")

  lazy val atedUrl: String = config.getString("urls.external.ated")

  lazy val revenueScotUrl: String = config.getString("urls.external.lbtScotland")

  private lazy val vatSignUpHost: String = config.getString("claim-vat-enrolment-frontend.host")

  def vatSignUpClaimSubscriptionUrl(vrn: String): String =
    s"$vatSignUpHost/claim-vat-enrolment/journey/$vrn?continueUrl=/vat-through-software/sign-up/sign-up-complete-client"

  def emacEnrollmentsUrl(enrolment: Enrolments): String =
    s"$enrolmentManagementFrontendHost/enrolment-management-frontend/$enrolment/request-access-tax-scheme?continue=%2Fbusiness-account"

  def emacDeenrolmentsUrl(enrolment: Enrolments): String =
    s"$enrolmentManagementFrontendHost/enrolment-management-frontend/$enrolment/remove-access-tax-scheme?continue=%2Fbusiness-account"

  private lazy val vatOssHost: String     = config.baseUrl("vat-oss-registration-frontend")
  private lazy val vatOssBaseUrl: String  = config.getString("urls.oss.baseUrl")
  lazy val vatOssExternalEntryUrl: String = vatOssBaseUrl + config.getString("urls.oss.externalEntry")
  lazy val vatOssExternalEntry: String    = vatOssHost + vatOssExternalEntryUrl

  private lazy val vatIossHost: String     = config.baseUrl("ioss-registration")
  private lazy val vatIossBaseUrl: String  = config.getString("urls.ioss.baseUrl")
  lazy val vatIossExternalEntryUrl: String = vatIossBaseUrl + config.getString("urls.ioss.externalEntry")
  lazy val vatIossExternalEntry: String    = vatIossHost + vatIossExternalEntryUrl

  lazy val atwdDeenrolmentUrl = s"$enrolmentManagementFrontendHost/enrolment-management-frontend/HMCE-ATWD-ORG/remove-warehouse?continue=/account"

  def lostCredentials(forgottenOption: ForgottenOptions): String =
    s"$basGatewayFrontendHost$basGatewayCredRecovery?continue_url=/account&recovery=$forgottenOption"

  private lazy val enrolmentStoreProxyHost: String = config.getString("enrolment-store-proxy.host")

  def checkUtrUrl(utr: String, saEnrolment: String): String =
    s"$enrolmentStoreProxyHost/enrolment-store-proxy/enrolment-store/enrolments/$saEnrolment~UTR~$utr/users?type=all&ignore-assignments=true"
  def checkSaGroupUrl(groupId: String, saEnrolment: String): String =
    s"$enrolmentStoreProxyHost/enrolment-store-proxy/enrolment-store/groups/$groupId/enrolments?type=principal&service=$saEnrolment"
  def checkEmpRefUrl(officeNumber: String, payeReference: String): String =
    s"$enrolmentStoreProxyHost/enrolment-store-proxy/enrolment-store/enrolments/IR-PAYE~TaxOfficeNumber~$officeNumber~TaxOfficeReference~$payeReference/users?type=principal"
  def getPensionsUrl(key: String): String = pensionsHost + config.getString(s"urls.external.pensions.$key")
  lazy val queryKnownFactsUrl: String     = s"$enrolmentStoreProxyHost/enrolment-store-proxy/enrolment-store/enrolments"
  lazy val enrolForSaUrl: String          = s"$taxEnrolmentsBaseUrl/tax-enrolments/groups/"

  lazy val saBaseUrl: String                           = config.baseUrl("sa")
  private lazy val pensionsHost: String                = config.getString("urls.external.pensions.host")
  lazy val googleTagManagerId: String                  = config.getString(s"google-tag-manager.id")
  private lazy val changeBusinessDetailsHost: String   = config.getString("urls.manage-vat-subscription-frontend.host")
  private lazy val changeBusinessDetailsUri: String    = config.getString("urls.manage-vat-subscription-frontend.changeBusinessDetails")
  lazy val changeBusinessDetailsUrl: String            = changeBusinessDetailsHost + changeBusinessDetailsUri
  private lazy val vatRegHost: String                  = config.getString("urls.vat-registration-frontend.host")
  lazy val vatRegHandoff: String                       = vatRegHost + config.getString("urls.vat-registration-frontend.handoff")
  lazy val identityVerificationFrontendBaseUrl: String = config.baseUrl("identity-verification-frontend")
  lazy val identityVerificationEnv: String             = config.getString("identity-verification-frontend.env")
  lazy val addTaxesHost: String                        = config.getString("add-taxes-frontend.host")
  private lazy val addTaxesEnvHost: String             = config.getString("add-taxes-frontend-environment.host")
  private lazy val awrsFrontendHost: String            = config.getString("urls.awrs-frontend.host")
  lazy val identityVerificationHost: String            = config.getString("identity-verification-frontend.host")
  private lazy val taxEnrolmentsBaseUrl: String        = config.baseUrl("tax-enrolments")

  lazy val getGovUkUrl = "https://www.gov.uk/find-hmrc-contacts/technical-support-with-vat-online-services"

  private lazy val ptaHost: String = config.getString("personal-tax-account.host")
  private lazy val ptaHomeUrl      = s"$ptaHost/personal-account"

  // TODO change to real host/url once known
  private lazy val ssttpHost: String       = config.getString("self-service-time-to-pay-frontend.host")
  private lazy val ssttpSuccessUrl: String = s"$ssttpHost/pay-what-you-owe-in-instalments/arrangement/determine-eligibility"
  lazy val ssttpFailUrl: String            = s"$ssttpHost/pay-what-you-owe-in-instalments/eligibility/not-enrolled"

  lazy val validOrigins: Seq[String] = Seq("pta-sa", "ssttp-sa", "bta-sa")

  def originServiceRouterEnrolmentSuccess(origin: String): String =
    origin.toLowerCase match {
      case "pta-sa"   => ptaHomeUrl
      case "ssttp-sa" => ssttpSuccessUrl
      case _          => getBusinessAccountUrl("home")
    }

  def originServiceRouterRequestedAccess(origin: String): String =
    origin.toLowerCase match {
      case "pta-sa"   => ptaHomeUrl
      case "ssttp-sa" => ssttpFailUrl
      case _          => getBusinessAccountUrl("home")
    }

  def languageLinks: Seq[(Language, String)] =
    Seq(
      (En, routes.LanguageSwitchController.switchToLanguage("english").url),
      (Cy, routes.LanguageSwitchController.switchToLanguage("cymraeg").url)
    )

  def now(): LocalDateTime = LocalDateTime.now()

  private lazy val citizensDetailsUrl: String = config.baseUrl("citizen-details")
  def designatoryDetailsUrl(identifier: String, value: String): String =
    if (identifier == "IR-SA") {
      s"$citizensDetailsUrl/citizen-details/sautr/$value"
    } else {
      s"$citizensDetailsUrl/citizen-details/nino/$value"
    }

  private lazy val desUrl: String    = config.baseUrl("des")
  def desConfig(key: String): String = config.getString(s"microservice.services.des.$key")

  def businessDetailsUrl(identifier: String, value: String): String =
    if (identifier == "nino") {
      s"$desUrl/registration/business-details/nino/$value"
    } else {
      s"$desUrl/registration/business-details/mtdbsa/$value"
    }

  private lazy val mtdItHost: String   = config.getString("income-tax-subscription-frontend.host")
  private lazy val mtdItSignup: String = config.getString("income-tax-subscription-frontend.claim-enrolment")
  lazy val mtdItUrl: String            = mtdItHost + mtdItSignup

  private val ivLocationForEnvironments: String        = config.getString("ivLocation")
  private val identityVerificationFrontendHost: String = config.getString("identity-verification-frontend.host")

  def ivUpliftUrl(origin: String): String = {
    val completionUrl = s"$addTaxesHost/business-account/add-tax/self-assessment/sa-iv-router?origin=$origin"
    val failureUrl    = s"$addTaxesHost/business-account/add-tax/self-assessment/sa-iv-router?origin=$origin"
    val url =
      s"$identityVerificationFrontendHost/$ivLocationForEnvironments/uplift?origin=$origin&confidenceLevel=250&completionURL=$completionUrl&failureURL=$failureUrl"
    url
  }

  private val pptFEHost: String = config.getString("plastic-packaging-tax-returns-frontend.host")
  def pptEnrolmentUrl()         = s"$pptFEHost${config.getString("plastic-packaging-tax-returns-frontend.enrolmentPptUrl")}"
  def pptRegisterUrl()          = s"$pptFEHost${config.getString("plastic-packaging-tax-returns-frontend.registerPpt")}"

  private def thresholdString: String    = conf.get[ConfigList]("vat-threshold").render(ConfigRenderOptions.concise())
  lazy val thresholds: Seq[VatThreshold] = Json.parse(thresholdString).as[List[VatThreshold]]

  private def deregThresholdString: String    = conf.get[ConfigList]("vat-dereg-threshold").render(ConfigRenderOptions.concise())
  lazy val deregThresholds: Seq[VatThreshold] = Json.parse(deregThresholdString).as[List[VatThreshold]]

  lazy val isKnownFactsCheckEnabled: Boolean = config.getConfBool("feature-toggles.vatKnownFactsCheck", defBool = false)
  lazy val VANContentChanges: Boolean =
    sys.props
      .get("feature-toggles.vanContentChanges")
      .map(_.toBoolean)
      .getOrElse(config.getBoolean("feature-toggles.vanContentChanges"))

  lazy val showUserResearchBanner: Boolean = config.getBoolean("feature-toggles.showUserResearchBanner")
  lazy val isServiceNavigationEnabled: Boolean = config.getBoolean("play-frontend-hmrc.forceServiceNavigation")


  def urBannerUrl(language: String): String = language match {
    case "cy" => config.getString("urls.urBanner") + "&Q_Language=CY"
    case _ => config.getString("urls.urBanner")
  }
}

trait FeatureToggles {
  val config: ServicesConfig
  final val sessionTimeoutInSeconds: Int   = 900
  final val sessionCountdownInSeconds: Int = 60
}
