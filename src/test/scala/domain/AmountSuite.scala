package es.eriktorr
package domain

import domain.generators.AmountGen.amountGen
import spec.JsonProtocolSpec
import spec.JsonProtocolSpec.{FailureJsonTestCase, SuccessJsonTestCase}

final class AmountSuite extends JsonProtocolSpec[Amount]:
  override protected val successTestCases: SuccessJsonTestCase[Amount] =
    testCasesFrom(
      (""""2 cups"""", 2.cups),
      (""""1.5 cups"""", 1.500d.cups),
      (""""1.5 cups"""", 1.cup.and_a_half),
      (""""1 cup"""", 1.cup),
      (""""2 large"""", 2.0d.large),
      (""""1 large"""", 1d.large),
      (""""899.9 large"""", 899.9d.large),
    )
  override protected val failureJsonTestCases: FailureJsonTestCase =
    testCasesFrom(
      (""""one cup"""", "Invalid amount value: one"),
      (""""2 pinches"""", "Unsupported unit: pinches"),
      (""""handful"""", "Invalid amount format: handful"),
    )
  checkCodec(amountGen())
