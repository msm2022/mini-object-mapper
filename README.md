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
- [Key Points](#key-points)
- [Limitations](#limitations)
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

<details>
  <summary><b>View example</b></summary>
  
 ```java
MiniObjectMapper mapper = new MiniObjectMapper();

// Configure mapping behavior
mapper.getConfigs().setVisibilityLevel(VisibilityLevel.DEFAULT);

// Serialize the object
Map<Object, Object> result = mapper.serialize(person);
```

</details>

## Deserialization

Reconstruct a Java object from a map-based structure.

<details>
<summary><b>View example</b></summary>
  
```java
MiniObjectMapper mapper = new MiniObjectMapper();

// Configure mapping behavior
mapper.getConfigs().setIgnoreTransientFields(true);
mapper.getConfigs().registerConverter(Date.class, new CustomConverter());

// Deserialize the map
Person person = mapper.deserialize(result, Person.class);
```

</details>

# Configuration

+ Mapping behavior can be customized through MappingConfig:

  + Defines the visibility level of fields included in mapping.

  + Exclude/Include static fields from mapping.
 
  + Exclude/Include transient fields from mapping.
 
  + Exclude/Include compiler-generated synthetic fields from mapping.
 
  + Skips fields that failed to get mapped during serialization.
 
  + Skips fields that failed to get assigned during deserialization.
 
## Annotations

Annotations are also available to customize property mapping and object creation.

### Visibility
Field eligibility and visibility are evaluated according to the following priority:

  + **@IgnoreMapping** (at field level): Always excludes the field, regardless of other annotations or configuration settings.
  + **@MappingProperty**(at field level): Explicitly includes the field, overriding static, transient, and synthetic field exclusion settings.
  + Field Modifiers: Static, transient, and synthetic fields are excluded according to the corresponding MappingConfig settings.
  + **@MappingVisibility** (at class level): If present on the declaring class, overrides the default visibility level defined in MappingConfig.
  + MappingConfig: Provides the default visibility level when @MappingVisibility is not present.

:warning:**Note:** @IgnoreMapping has the highest priority. A field annotated with both @IgnoreMapping and @MappingProperty is excluded.

:warning:**Note**: Subclasses do not inherit the visibility settings defined by the @MappingVisibility annotation on their superclass.

### Creation

 + **@MappingImplementor** (at class level): Specifies the concrete implementation to instantiate when the target type is an interface or abstract class. The specified implementation must be a concrete subtype of the annotated type. Otherwise, a MappingException is thrown.

 + **@MappingCreator** (for constructors): Identifies the constructor to use for object creation. If no constructor is annotated, the mapper falls back to a no-argument constructor.

:warning:**Note:** Constructor parameter names must be preserved in the compiled bytecode for parameterized constructors to be used during deserialization. (See [Requirements](#requirements))

Constructor Selection Priority:
 + If exactly one constructor is annotated with @MappingCreator, it is selected.
 + If multiple constructors are annotated, a CreationException is thrown.
 + If no constructor is annotated, a no-argument constructor is selected.
 + If no suitable constructor is found, a CreationException is thrown.

# Exception Handling

**MappingException**: Represents errors occurring during mapping operations.

**CreationException**: Represents errors occurring during object instantiation.

# Key Points

The following points describe the mapper's behavior and how it handles different types:
 + **Nested structures**: All supported types can be nested within other supported types.
 + **Map keys and values**: During serialization, both map keys and values are converted recursively, provided their types are supported.
 + **Serialization output**:
   + Maps and ordinary Java objects are converted to LinkedHashMap.
   + Arrays and collections are converted to ArrayList.
   + Optional values are serialized as their contained values. Empty optionals are represented as null.
   + Other supported simple types retain their original types unless a custom converter is applied.
 + **Field name conflicts**: If a subclass declares a field with the same name as a field in its superclass, the subclass field takes precedence. The superclass field is ignored.
 + **Enum serialization**: Enum constants are converted to their names using Enum.name().
 + **Property names**: Field names are used as map keys by default. You can specify a different property name using @MappingProperty(name = "...").
 + **Custom conversions**: Custom converters can be registered through MappingConfig to define how specific types are serialized and deserialized.
 + **Circular reference detection**: During serialization, the mapper tracks objects along the current traversal path. Before processing an object, it checks whether that object has already been encountered on the current path. If so, a circular reference is detected and handled according to the mapper's configuration. Once processing is complete, the object is removed from the tracking set. This allows the same object to appear in separate branches without being incorrectly treated as a circular reference.

# Limitations

The following features are not currently supported:
 + **Non-static inner classes**: Deserialization of non-static inner classes is not supported because their instantiation requires an enclosing class instance.
 + **Generic array types**: Fields declared using GenericArrayType are not supported.
 + **@MappingImplementor on fields**: This annotation cannot be used to specify concrete implementations for individual fields.
 + **Object caching**: No caching mechanism is implemented during serialization or deserialization. Consequently, shared object references are not preserved, and circular references are not reconstructed as shared references during deserialization.

# Requirements
+ Java 25
+ Compiler Parameters: Enable the **maven.compiler.parameters** option to preserve method and constructor parameter names in compiled bytecode, allowing the mapper to access them through reflection.



