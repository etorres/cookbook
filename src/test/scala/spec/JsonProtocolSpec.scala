package es.eriktorr
package spec

import cats.implicits.toShow
import cats.{Eq, Show}
import difflicious.Differ
import difflicious.scalatest.ScalatestDiff.*
import io.circe.testing.{ArbitraryInstances, CodecTests}
import io.circe.{Decoder, Encoder}
import org.scalacheck.{Arbitrary, Gen}
import org.scalatest.EitherValues
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.prop.{TableDrivenPropertyChecks, TableFor2}
import org.scalatestplus.scalacheck.Checkers
import org.tpolecat.typename.TypeName
import org.typelevel.discipline.scalatest.FunSuiteDiscipline

trait JsonProtocolSpec[A]
    extends AnyFunSuite
    with FunSuiteDiscipline
    with Checkers
    with TableDrivenPropertyChecks
    with EitherValues:
  protected val successTestCases: JsonProtocolSpec.SuccessJsonTestCase[A] = testCasesFrom()

  protected val failureJsonTestCases: JsonProtocolSpec.FailureJsonTestCase = testCasesFrom()

  final protected def testCasesFrom[T](rows: (String, T)*): TableFor2[String, T] =
    Table[String, T](
      ("json", "expected"),
      rows*,
    )

  final protected def checkCodec(
      genA: Gen[A],
  )(using
      decoderA: Decoder[A],
      encoderA: Encoder[A],
      eqA: Eq[A],
      showA: Show[A],
      typenameA: TypeName[A],
  ): Unit =
    val className = typenameA.value

    given Arbitrary[A] = Arbitrary(genA)
    import ArbitraryInstances.given

    checkAll(s"Codec[$className]", CodecTests[A].codec)

    if successTestCases.nonEmpty then
      test(s"Codec[$className] should decode JSON that's known to be good"):
        val differA = Differ.useEquals[A](_.show)
        forEvery(successTestCases): (json, expectedValue) =>
          differA.assertNoDiff(io.circe.parser.decode[A](json).value, expectedValue)

      test(s"Codec[$className] should produce the expected results"):
        import io.circe.syntax.*
        forEvery(successTestCases): (expectedJson, value) =>
          Differ[String].assertNoDiff(value.asJson.spaces2, expectedJson)

    if failureJsonTestCases.nonEmpty then
      test(s"Codec[$className] should fail to decode invalid JSON with expected errors 222") {
        forEvery(failureJsonTestCases): (json, expectedErrorSubstring) =>
          val result = io.circe.parser.decode[A](json)
          val error = result.left.value
          assert(
            error.getMessage.contains(expectedErrorSubstring),
            s"Error message '${error.getMessage}' did not contain '$expectedErrorSubstring'",
          )
      }

object JsonProtocolSpec:
  type SuccessJsonTestCase[A] = TableFor2[String, A]
  type FailureJsonTestCase = TableFor2[String, String]
