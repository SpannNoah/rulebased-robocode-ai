# Rule-Based AI Decision System (Java)

This project implements a **rule-based reasoning system for game AI**, allowing a computer-controlled player to make decisions based on structured facts and IF–THEN rules rather than hardcoded logic. The system demonstrates how data-driven reasoning can be applied to gameplay scenarios while remaining modular, extensible, and easy to reason about.

The implementation is inspired by the framework described in *Artificial Intelligence for Games, 2nd Edition* by Ian Millington and John Funge.

---

## Overview

Traditional AI behavior is often tightly coupled to code logic, making it difficult to extend or reason about complex decision-making. This project addresses that problem by separating **knowledge representation**, **rule evaluation**, and **action execution** into distinct systems.

A centralized knowledge base stores facts about the game world, while a rule engine evaluates those facts each update cycle to determine appropriate actions for a computer-controlled player.

---

## System Architecture

The system is composed of three major parts: a fact database, a rule and matching system, and a reasoning loop that ties them together.

### Fact Database

The AI’s understanding of the game world is represented as a structured fact database.

- Centralized knowledge store that represents current game state
- Facts are organized hierarchically to support efficient lookup and matching
- Data-driven design allows AI behavior to change without modifying core logic

This structure enables expressive queries such as determining enemy visibility, movement state, or positional relationships.

---

### Rules and Matching

AI behavior is defined using rules that operate on the fact database.

- Rules consist of conditions and actions expressed through matching patterns
- Matching logic evaluates the current database state to determine valid rules
- Rules are decoupled from raw data representation, improving maintainability

By separating rule definition from data storage, the system supports cleaner logic and easier extension.

---

### Reasoning Loop

Each update cycle follows a consistent reasoning process:

1. Evaluate the current set of facts in the database  
2. Match all applicable rules  
3. Resolve conflicts using rule priorities  
4. Execute selected actions  
5. Update the database with new or modified facts  

This loop allows the AI to react dynamically to changes in game state.

---

## Design Decisions

Several key design decisions were made to improve clarity, extensibility, and control:

- **Separation of concerns** between data storage, rule evaluation, and execution  
- **Matching patterns as first-class abstractions** to keep rule logic readable  
- **Rule priorities** introduced to resolve conflicts when multiple rules match  
- **Behavior categorization** (e.g., movement vs combat) to allow parallel decision-making  

These choices emphasize long-term maintainability over ad-hoc behavior scripting.

---

## Limitations and Improvements

Initial versions of the system exposed several limitations common to basic rule-based AI:

- Only one action could execute per update
- All rules had equal priority
- No support for parallel behaviors

To address these issues, the system was extended with:

- **Priority-based rule resolution**, executing the highest-priority valid rule
- **Rule categorization**, allowing movement and combat behaviors to execute in parallel

While these changes slightly increased processing cost, the impact was minimal and resulted in more believable and flexible AI behavior.

---

## What This Demonstrates

- AI system architecture and design
- Data-driven gameplay logic
- Rule-based decision making
- Extensible and maintainable AI frameworks
- Practical tradeoffs in gameplay AI development

---

## Technologies

- Java
- Rule-based AI architecture
- Data-driven decision making

