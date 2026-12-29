Mini Object Mapper

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-Project-blue?logo=apachemaven)

<div align="center">
A lightweight Java library for converting Java objects into map-based structures and reconstructing objects from maps.
</div>

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Usage](#usage)
- [Configuration](#configuration)
- [Exception Handling](#exception-handling)
- [Requirements](#requirements)

# Overview

Mini Object Mapper provides reflection-based serialization and deserialization of Java objects. It supports nested objects, generic types, configurable mapping rules, and custom type conversion.

# Features

+ Reflection-based object serialization and deserialization.
+ Support for nested objects and complex data structures.
+ Generic type inspection.
+ Configurable property visibility.
+ Custom mapping annotations.
+ Custom type converters.
+ Configurable object creation through constructors.
+ Circular reference detection.

# Usage

+ See MiniObjectMapperTest as a sample of how to do Serialization/deserialization.
+ See CustomConverterTest as a sample of how to define a custom converter for a specific type.


## Serialization

<details> <summary><b>View example</b></summary>

MiniObjectMapper mapper = new MiniObjectMapper();

// Configure mapping behavior
mapper.getConfigs().setVisibilityLevel(VisibilityLevel.DEFAULT);

// Serialize the object
Map<Object, Object> result = mapper.serialize(person);

</details>

## Deserialization

Reconstruct a Java object from a map-based structure.

<details>
<summary><b>View example</b></summary>
MiniObjectMapper mapper = new MiniObjectMapper();

// Configure mapping behavior
mapper.getConfigs().setIgnoreTransientFields(true);
mapper.getConfigs().registerConverter(Date.class, new CustomConverter());

// Deserialize the map
Person person = mapper.deserialize(result, Person.class);

</details>

# Configuration

+ Mapping behavior can be customized through MappingConfig:

  + Defines the visibility level of fields included in mapping.

  + Exclude/Include static fields from mapping.
 
  + Exclude/Include transient fields from mapping.
 
  + Exclude/Include compiler-generated synthetic fields from mapping.
 
  + Skips fields that failed to get mapped during serialization.
 
  + Skips fields that failed to get assigned during deserialization.

+ Annotations are also available to customize property mapping and object creation.

  + @IgnoreMapping: Excludes a field from mapping.

  + @MappingProperty: Includes a field from mapping and can customize the mapped property name.

  + @MappingVisibility: Overrides the default visibility level.

  + @MappingCreator: Specifies a constructor or factory method for object creation.

  + @MappingImplementor: Specifies a concrete implementation for an abstract type or interface.

# Exception Handling

**MappingException**: Represents errors occurring during mapping operations.

**CreationException**: Represents errors occurring during object instantiation.

# Requirements
+ Java 25
+ Compiler Parameters: Enable the **maven.compiler.parameters** option to preserve method and constructor parameter names in compiled bytecode, allowing the mapper to access them through reflection.



