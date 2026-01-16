# JSON Serialization Explained with a Recipe Example

A good example to explain JSON serialization is the process of converting a real-world, structured concept, such as a recipe, into a universal data format that can be easily stored, transmitted, and read by different systems, like a website or mobile app.

## The Recipe Example

Imagine you have a physical recipe card with information organized for a human to read:

Recipe Card (In-Memory Object):

* Title: Chocolate Chip Cookies
* Prep Time: 15 minutes
* Cook Time: 10 minutes
* Servings: 24
* Ingredients:
* Flour: 2 cups
* Sugar: 1 cup
* Chocolate Chips: 1.5 cups
* Butter: 1 cup
* Eggs: 2 large

Steps:

* Preheat oven to 375°F.
* Mix dry ingredients.
* Mix wet ingredients.
* Combine and add chocolate chips.
* Bake for 10 minutes.

## Serialization: The Conversion Process

Serialization is the act of taking this neatly structured information (the in-memory object) and flattening it into a single, standard string of text that follows the rules of JSON (JavaScript Object Notation). This string can be easily sent over the internet or saved to a file.

The resulting JSON string would look like this:

```json
{
  "title": "Chocolate Chip Cookies",
  "prepTime": "15 minutes",
  "cookTime": "10 minutes",
  "servings": 24,
  "ingredients": [
    { "item": "Flour", "amount": "2 cups" },
    { "item": "Sugar", "amount": "1 cup" },
    { "item": "Chocolate Chips", "amount": "1.5 cups" },
    { "item": "Butter", "amount": "1 cup" },
    { "item": "Eggs", "amount": "2 large" }
  ],
  "steps": [
    "Preheat oven to 375°F.",
    "Mix dry ingredients.",
    "Mix wet ingredients.",
    "Combine and add chocolate chips.",
    "Bake for 10 minutes."
  ]
}
```

Why this is a good example:

__Relatability__: Everyone understands a recipe and its components (title, ingredients, steps).

__Structure__: The example clearly demonstrates how complex data types (lists of ingredients, lists of steps) are represented using JSON's arrays ([]) and objects ({}).

__Real-World Use Case__: This is exactly how recipes on a website are often stored in a database and sent to your browser to be displayed.

__The "Why"__: The JSON string is universally readable. A Python program could read this text string and understand its structure, as could a JavaScript app, a Java backend, or a C# service, allowing seamless data exchange between different systems.

In summary, serialization is like translating the structured information from a physical recipe card into a universal, plain text recipe that any digital kitchen can read and follow.

## Circe: Functional JSON Handling in Scala

Circe is a popular, functional JSON library for the Scala programming language, enabling easy encoding (writing) and decoding (reading) of JSON data to and from Scala types like case classes, leveraging Cats and Shapeless for powerful compile-time derivation. It focuses on type safety, performance, and flexibility, providing an abstract syntax tree (AST) for JSON, zipper-like cursors for manipulation, and modules for parsing (via Jawn) and integration with other libraries like http4s and Tapir.

Key Features & Concepts:

* __Encode/Decode Type Classes__: Uses Encoder[A] to convert Scala types A to Json and Decoder[A] to parse Json into A, handling errors gracefully.
* __Compile-Time Derivation__: Automatically generates codecs for case classes using Shapeless, reducing boilerplate.
* __Functional & Type-Safe__: Integrates with the functional programming ecosystem (Cats), promoting robust, type-safe JSON handling.
* __JSON AST & Zippers__: Provides core structures for representing JSON and tools (zippers) for navigating and modifying JSON trees.
* __Modular Design__: Broken into modules for core functionality, parsing (JVM/JS), numbers, and integrations.
* __Performance__: Includes benchmarks and focuses on efficient handling of JSON.

Common Uses:

* Building RESTful APIs with http4s and Tapir.
* Processing configuration files (e.g., with circe-config).
* Data serialization and deserialization in Scala applications.

## Testing Custom Circe Codecs

The Circe "Codec Testing" page explains how to verify that custom JSON codecs obey round-trip and serialization laws using `CodecTests` with ScalaCheck and Discipline: https://circe.github.io/circe/codecs/testing.html

Typelevel's __Discipline__ is a Scala library designed to help developers test that their type class instances satisfy the expected laws (e.g., associativity, identity, commutativity). Originally developed for the Spire library, it is now widely used across the Typelevel ecosystem (including Cats) to ensure that type class implementations are correct and consistent.

Key aspects of the Discipline library include:

* __Law Checking__: It facilitates "law checking" for type classes, ensuring instances abide by mathematical rules.
* __Preventing Redundant Checks__: Discipline is designed to avoid checking derived laws multiple times, optimizing the testing process.
* __Integration__: It provides bindings for test frameworks (like ScalaCheck) to run these law tests easily.
* __Cross-Platform__: The library supports Scala JVM, Scala.js, and Scala Native.

It is primarily used by library authors defining type classes, rather than end-users who are just consuming them. 

## Limitations of Standard Circe Codec Testing

Standard Circe codec testing (like `CodecTests`) checks that your JSON encoders/decoders obey laws such as round-tripping and error consistency, but it doesn’t guard against accidentally breaking real JSON formats used in your system. For example, if you change a case class (e.g., rename or change a field), the property tests can still pass while the produced JSON can become incompatible with existing data or external systems—because they don’t validate against concrete, expected examples. Writing manual example-based tests for every scenario is painful and error-prone.

The Solution — Golden Testing with circe-golden: https://github.com/circe/circe-golden/

The __circe-golden__ Scala library introduces golden tests for Circe codecs. Instead of only relying on laws or handcrafted examples, this approach automatically:

1. Generates representative JSON examples using existing Arbitrary (ScalaCheck) instances.
2. Serializes values to JSON the first time you run the test and saves those JSON blobs as “golden” files in your test resources.
3. On subsequent runs, it ensures that:
   * The current decoder can still decode the golden JSON,
   * The current encoder produces exactly the same JSON for the same value.

This gives you example-based regression checks with minimal manual maintenance: if your codec changes break compatibility with previously accepted JSON formats, the golden test will fail, alerting you to potential breakage.

In short: circe-golden adds automatic golden tests to your Circe codec suite so you can easily catch JSON compatibility regressions without writing lots of manual tests.

## Project Overview

This project provides a robust, type-safe domain model for representing recipes, ingredients, and quantities in Scala. The core business logic centers around:

- **Domain Modeling**: The main entities are `Recipe`, `Ingredient`, and `Amount`. Each is modeled with strong types and refined constraints to ensure data validity (e.g., non-blank strings, numeric ranges, and valid time durations).
- **Refined Types**: The project uses custom refinement logic to enforce business rules at compile-time and runtime, such as ensuring preparation times are within realistic bounds and ingredient names are non-empty.
- **Serialization**: JSON serialization and deserialization are handled using Circe, with codecs derived for all domain types. Special care is taken to ensure that the JSON representation is both human-readable and robust against changes.
- **Error Handling**: All validation failures are captured as well-defined error types, making it easy to diagnose and handle invalid data throughout the application.
- **Testing**: Testing is a first-class concern. The project includes property-based testing for codecs and domain logic, as well as golden tests to prevent accidental changes to the JSON format. Generators for domain types are organized in dedicated packages to support comprehensive and maintainable test suites.

This architecture ensures that recipes and their components are always valid, serialization is reliable, and future changes are safeguarded by a strong suite of automated tests.
