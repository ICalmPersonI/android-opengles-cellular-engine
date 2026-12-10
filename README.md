# Cellular Engine

A GPU-accelerated cellular automata engine for Android, featuring a custom domain-specific language (DSL) for defining simulation rules.

Cellular Engine explores efficient cellular automata simulation using OpenGL ES, combining GPU-based computation, a configurable rule system, and an interactive Android application.

<details>
  <summary>UI Screenshots — Light and Dark Themes</summary>

| Light Theme                                                      | Dark Theme                                                     |
|------------------------------------------------------------------|----------------------------------------------------------------|
| ![Light Theme](images/cellular_field_interaction_mode_light.png) | ![Dark Theme](images/cellular_field_interaction_mode_dark.png) |
| ![Light Theme](images/cellular_field_draw_mode_light.png)        | ![Dark Theme](images/cellular_field_draw_mode_dark.png)        |
| ![Light Theme](images/cellular_field_view_mode_light.png)        | ![Dark Theme](images/cellular_field_view_mode_dark.png)        |
| ![Light Theme](images/cellular_feild_rule_selector_light.png)    | ![Dark Theme](images/cellular_feild_rule_selector_dark.png)    |
| ![Light Theme](images/rule_list_light.png)                       | ![Dark Theme](images/rule_list_dark.png)                       |
| ![Light Theme](images/rule_editor_light.png)                     | ![Dark Theme](images/rule_editor_dark.png)                     |
| ![Light Theme](images/rule_editor_specification_light.png)       | ![Dark Theme](images/rule_editor_specification_dark.png)       |
| ![Light Theme](images/settings_light.png)                        | ![Dark Theme](images/settings_dark.png)                        |
| ![Light Theme](images/settings_expanded_light.png)               | ![Dark Theme](images/settings_expanded_dark.png)               |

</details>

<details>
<summary>Demo</summary>

<a href="https://drive.google.com/file/d/1HM2SHm08vfjn43JV1Mik4ui9dCE1uHZG/view?usp=sharing">
  <img src="images/demo_preview.png" alt="Watch the demo" width="320" height="640">
</a>

</details>

## Features

- **GPU-accelerated simulation** — generation computation using OpenGL ES.
- **Custom rule DSL** — define cell states, neighborhood conditions, state transitions, initial configurations, and color schemes.
- **Real-time simple statistics** — monitor the current generation, generation rate, and generation execution time.
- **Interactive grid editing** — modify cells while the simulation is running or paused.
- **Configurable visualization** — assign colors to cell states through custom color schemes.
- **Android integration** — native Android Views, OpenGL ES rendering, and Room persistence.

## Performance

The engine is designed to process large cellular grids efficiently by using the GPU for generation computation.

The following are observed execution times on a tested Android emulator and budget Android devices.

### Rule: Generations

| Environment                                         | Grid size | Observed task execution time |                                               Video |
|-----------------------------------------------------|---:|-----------------------------:|----------------------------------------------------:|
| Android emulator (RTX 5050 8GB)                | 16,384 × 16,384 |                      < 10 ms | [Link](https://drive.google.com/file/d/1_FjOhi3NfdLyRmOjuRiiYzOn69t2uMPG/view?usp=sharing) |
| Unisoc ums9230 3GB (Budget phone) | 1,024 × 1,024 |                      < 10 ms |    [Link](https://drive.google.com/file/d/1bJsv-wsDeT3OykzbGU2em0OIrr8GbqrC/view?usp=sharing) |
| Unisoc ums9230 3GB (Budget phone) | 2,048 × 2,048 |                      < 25 ms |     [Link](https://drive.google.com/file/d/1Uj-rxacLQKDUVgp1O5_QgH7z6U6Z8U9t/view?usp=sharing) |

### Rule: Forest

| Environment                                         | Grid size | Observed task execution time |                                                 Video |
|-----------------------------------------------------|---:|-----------------------------:|------------------------------------------------------:|
| Android emulator (RTX 5050 8GB)                | 16,384 × 16,384 |                      < 10 ms | [Link](https://drive.google.com/file/d/1dtfbLqMB-zZ1jmocQKAfmaHSOIZ8wAMc/view?usp=sharing) |
| Unisoc ums9230 3GB (Budget phone) | 1,024 × 1,024 |                      < 10 ms |           [Link](https://drive.google.com/file/d/1h5ghwOYVZ2JbC03znG085HcRIdjLHS1i/view?usp=sharing) |
| Unisoc ums9230 3GB (Budget phone) | 2,048 × 2,048 |                      < 45 ms |           [Link](https://drive.google.com/file/d/1Ayg3udGelamiXcWGWmkWZPJCHrGirdTz/view?usp=sharing) |

**Measurement methodology**

Execution time is measured across the GPU task lifecycle, from `begin()` to `onEnd()`, through the engine's [OffRenderProcessorTask](cellular-engine/gl/api/src/main/java/com/calmperson/api/gl/off_render_processor/task/OffRenderProcessorTask.kt) processing mechanism.

The measured duration includes GPU command submission and completion waiting. It represents the observed execution time of a simulation task, rather than isolated GPU shader execution time.

Results depend on the simulation rule, device hardware, and execution conditions. The measurements are intended to demonstrate practical performance under specific conditions, not to serve as standardized hardware benchmarks.

## Custom Rule DSL

Cellular Engine includes a custom domain-specific language for describing cellular automata rules without hardcoding each rule into the application.

The DSL supports:

- Initial grid configurations.
- Cell state definitions.
- Neighborhood-based conditions.
- State transition logic.
- Output state selection.
- Custom state color schemes.

### Example: Generations

The following example illustrates a Generations-style cellular automaton with three initial states: dead, alive, and rotten. Living cells follow a Conway-style neighbor-count rule, while rotten cells progress through additional states.

```text
initial_state = radial_waves(128);

struct:
state(3);

definitions:
DEAD: self.state == 0;
ALIVE: self.state == 1;
ROTTEN: self.state > 1;

ALIVE_NEIGHBORS:
(nw.state == 1) + (n.state == 1) + (ne.state == 1) +
(w.state == 1) + (e.state == 1) +
(sw.state == 1) + (s.state == 1) + (se.state == 1);

states:
NEXT_STATE:
state = ALIVE && (ALIVE_NEIGHBORS == 2 || ALIVE_NEIGHBORS == 3) -> 1;
       ALIVE -> 2;
       ALIVE_NEIGHBORS == 3 -> 1;
       ROTTEN -> self.state + 1;
       default -> self.state;

output:
default -> NEXT_STATE;

color_scheme:
colors[0] = #FF000000;
colors[1] = #FF800F2F;
colors[2] = #FFA4133C;
colors[3] = #FFC9184A;
colors[4] = #FFFF4D6D;
colors[5] = #FFFF758F;
colors[6] = #FFFF8FA3;
colors[7] = #FFFFB3C1;
```

The example demonstrates how a simulation rule can describe cell states, neighbor-dependent conditions, state transitions, and visualization settings in one definition.
The detailed DSL documentation is [here](app/typography/src/main/res/raw/rule_editor_documentation.md).

# Architecture

The engine separates GPU-based simulation from rendering through dedicated processing paths and two OpenGL ES contexts. Its architecture evolved from a CPU-based simulation with GPU rendering into a fully GPU-resident computation pipeline, followed by a task scheduling system designed to manage asynchronous GPU execution.

## From CPU-Based Simulation to GPU Computation

The original goal was to simulate large cellular automata grids while maintaining responsive rendering. From the beginning, the focus was on supporting large grids with fast generation updates rather than implementing yet another version of Conway's Game of Life.

Initially, the CPU was responsible for computing each generation, while the GPU handled rendering. However, Android's standard `View` system proved unsuitable for efficiently rendering large grids, so rendering was moved to OpenGL ES.

After implementing GPU rendering, significant effort went into optimizing CPU-based simulation. These optimizations produced reasonable results on the emulator, but performance on a physical device remained insufficient: computing a single generation of a 1024 × 1024 grid could introduce delays of up to approximately 100 ms.

Another bottleneck emerged from transferring grid data between CPU memory and GPU memory. The transfer overhead limited performance, while the CPU-based approach required additional synchronization between computation and rendering.

The key architectural change was to move both the grid data and generation computations entirely to the GPU. Instead of storing the grid in CPU RAM and transferring updated data for rendering, the engine keeps the grid in GPU memory and uses a fragment shader to compute successive generations.

This approach aligns naturally with the cellular automaton model: each cell's next state can be calculated in parallel from the current grid state.

As a result, simulation and rendering operate on GPU-resident data without requiring the entire grid to be transferred between CPU and GPU for every generation. The GPU handles both computation and rendering, while the CPU primarily orchestrates execution.

# Separating Computation and Rendering

## OpenGL ES Context Separation

The engine uses two independent OpenGL ES contexts with distinct execution responsibilities:

- **[OnRenderGlContext](cellular-engine/gl/api/src/main/java/com/calmperson/api/gl/gl_object/context/OnRenderGlContext.kt)** — handles rendering.
- **[OffRenderGlContext](cellular-engine/gl/api/src/main/java/com/calmperson/api/gl/gl_object/context/OffRenderGlContext.kt)** — handles GPU computation and other non-rendering operations.

Each context maintains its own execution state. However, the contexts can access compatible shared OpenGL resources, such as textures, without transferring their contents between separate resource stores. Resource sharing does not imply shared ownership or shared execution state; access to shared resources is coordinated by the engine's architecture.

This separation isolates rendering from GPU computation while allowing both contexts to operate on the same underlying resources.

### Coroutine-Based Context Execution

The engine uses Kotlin coroutines to implement the main processing loops for its OpenGL contexts. Each loop runs on a coroutine context backed by an `ExecutorService`, providing a shared execution infrastructure for context-bound operations and external coroutine calls.

The main loop executes a regular, non-suspending function, `block: () -> Long`, which performs one iteration of context-bound operations and returns a value controlling the loop's subsequent behavior. Because the block is not a suspending function, its operations execute sequentially without coroutine suspension points within the processing sequence.

After the block completes, the loop flushes the deferred deletion queue and interprets the returned value. It can continue immediately, interrupt the loop, or suspend for a specified interval using `delay(waitMs)`. At the end of each iteration, `yield()` provides a cooperative scheduling point before the next iteration begins.

External operations associated with a context are dispatched through its [GlContextScope](cellular-engine/gl/impl/src/main/java/com/calmperson/impl/gl/coroutine_scope/GlContextScopeImpl.kt), which uses `withContext()` to execute them on the context's coroutine dispatcher. This allows calls originating from other coroutine dispatchers to participate in the context's execution flow without directly interrupting an ongoing processing block.

By placing suspension points at iteration boundaries, the engine establishes controlled handoff points between the main processing loop and externally dispatched operations. This preserves the sequential execution of each iteration while allowing context-bound calls to be processed between iterations.

## Asynchronous GPU Task Lifecycle

GPU command execution is asynchronous from the CPU's perspective. Submitting a GPU command does not mean that the corresponding GPU work has completed. The engine therefore uses a task-oriented mechanism to submit operations, track their completion, and perform the necessary follow-up processing.

### Task Abstraction and States

The abstract [OffRenderProcessorTask](cellular-engine/gl/api/src/main/java/com/calmperson/api/gl/off_render_processor/task/OffRenderProcessorTask.kt) class defines a common lifecycle for GPU operations. Concrete task implementations extend this class and provide the operations specific to their purpose.

Each task progresses through three states:

- **Idle** — the task has not started.
- **Processing** — its GPU work has been submitted but has not yet completed.
- **Complete** — the associated GPU fence has signaled completion.

The task lifecycle is implemented through the following methods:

- `begin()` — submits the task's GPU operations.
- `createFence()` — creates a GPU fence after the operations have been submitted.
- `updateState()` — checks the fence status and updates the task state.
- `onEnd()` — performs completion-related processing after the GPU work finishes.
- `release()` — releases task-specific resources when necessary.

### Execution and Completion Tracking

When a task starts, `begin()` submits its GPU commands, after which a fence is created to track their completion. Because command submission is asynchronous, the processor cannot assume that the GPU has finished executing the commands when submission returns.

Instead, [OffRenderProcessorTaskQueue](cellular-engine/gl/impl/src/main/java/com/calmperson/impl/gl/off_render_processor/OffRenderProcessorTaskQueue.kt) periodically checks the task's state through `updateState()`. Once the fence signals completion, the processor invokes `onEnd()`, destroys the fence, and releases resources as appropriate.

This mechanism separates command submission from completion handling, allowing the CPU-side scheduler to manage GPU work without requiring immediate results.

## Task Scheduling and Priorities

[OffRenderProcessor](cellular-engine/gl/impl/src/main/java/com/calmperson/impl/gl/off_render_processor/OffRenderProcessorImpl.kt) manages GPU tasks within [OffRenderGlContext](cellular-engine/gl/api/src/main/java/com/calmperson/api/gl/gl_object/context/OffRenderGlContext.kt). It maintains the task queues, starts tasks, monitors their completion, and coordinates completion callbacks and resource cleanup.

The scheduler distinguishes between regular tasks and repeatable tasks.

**Regular tasks** have higher priority and are processed before repeatable tasks when the processor is ready to handle them. They are suitable for operations that need to be executed on demand.

**Repeatable tasks** have lower priority and are intended for operations that must run repeatedly, such as computing successive cellular automaton generations. After a successful execution, a repeatable task is returned to the end of the repeatable-task queue, provided it remains active.

This priority scheme allows one-time operations to take precedence over recurring GPU work.

The processor can also apply a configurable delay after starting a repeatable task. This controls the interval between successive executions and can reduce unnecessary polling while the GPU is processing the submitted work.

The processing loop is activated when work becomes available. When the task queues become empty, the processor releases the queue and interrupts the loop. This prevents `OffRenderGlContext` from remaining continuously active when there are no tasks to process.

## Extensibility

The task-oriented architecture is not limited to cellular automaton generation. GPU operations such as clearing, reading, and writing textures can also be represented as regular tasks.

These operations are implemented in the `cellular-engine:spatial-grid:impl` module and use the same scheduling and lifecycle mechanism as other GPU tasks.

By separating task-specific operations from execution management, the engine provides a reusable mechanism for coordinating different types of GPU work without duplicating task scheduling and completion-handling logic.

Overall, the architecture combines separate rendering and computation contexts, coroutine-based execution, fence-based GPU completion tracking, and priority-aware task scheduling. Together, these components provide the foundation for asynchronous cellular automaton computation and other GPU-based operations.
# Synchronization Buffers

Two synchronization buffers have been implemented: [ThreadSafeDoubleBuffer](cellular-engine/gl/api/src/main/java/com/calmperson/api/gl/thread_safe_double_buffer/ThreadSafeDoubleBuffer.kt) and [ThreadSafeTripleBuffer](cellular-engine/gl/api/src/main/java/com/calmperson/api/gl/thread_safe_triple_buffer/ThreadSafeTripleBuffer.kt). Although both serve as thread-safe buffer management mechanisms, they address fundamentally different synchronization requirements.

## ThreadSafeDoubleBuffer

`ThreadSafeDoubleBuffer` was designed to synchronize a `GLContext` with local CPU-side data. It uses two buffers:

- **Front buffer** — intended for read-only access.
- **Back buffer** — used to modify data before it becomes available through the front buffer.

The implementation provides `lockBackBuffer()` and `unlockBackBuffer()` to prevent a swap while the back buffer is being modified. A swap is performed only when the back buffer has been marked as changed and is no longer locked.

This approach ensures data consistency but requires explicit coordination between buffer modification and swapping.

## ThreadSafeTripleBuffer

`ThreadSafeTripleBuffer` was introduced to address synchronization challenges involving `OnRenderGLContext`, `OffRenderGLContext`, and CPU-side processing. However, its design is not limited to this specific use case.

It uses three buffers:

- **Front buffer** — available for reading.
- **Pending buffer** — contains updated data waiting to become the front buffer.
- **Back buffer** — used to prepare the next update.

The additional buffer separates data preparation from publication, allowing producers and consumers to operate more independently.

## Motivation for Triple Buffering

Over time, a limitation of the previous approach became apparent: `OffRenderProcessor` could not hand over the back buffer for swapping until `OffRenderProcessorTask` had completed its execution.

This introduced two problems:

1. **Occasional freezes.** Buffer handoffs could be delayed while processing tasks were still running.
2. **Synchronization contention.** When `OnRenderGLContext` and `OffRenderGLContext` operated at similar frequencies, their execution could become synchronized in a way that prevented either context from finding a suitable opportunity to swap buffers. This could effectively stall buffer exchange.

## How Triple Buffering Solves the Problem

Triple buffering removes the need to coordinate buffer availability through a long-lived lock during data modification or reading.

Instead, the workflow separates data preparation from buffer publication:

1. `OffRenderProcessor` modifies the back buffer.
2. Once the update is ready, `updatePendingBuffer()` exchanges the back and pending buffers and marks the pending buffer as changed.
3. `OnRenderGLContext` can independently poll for updates and call `swap()` when a new pending buffer is available.
4. The swap publishes the pending buffer as the new front buffer, making the updated data available to readers.

As a result, `OnRenderGLContext` no longer needs to compete for a swap opportunity with the data preparation process. It can check for updates at its own pace, independently of the producer's processing cycle.

The implementation no longer requires explicit buffer locking throughout read or modification operations. A lightweight lock is sufficient to protect the short buffer-exchange operations and prevent `updatePendingBuffer()` and `swap()` from modifying the buffer references concurrently.

## Summary

The key difference between the two implementations is their synchronization model:

- **`ThreadSafeDoubleBuffer`** relies on explicit back-buffer locking to prevent swapping while data is being modified.
- **`ThreadSafeTripleBuffer`** introduces a pending buffer to decouple data preparation from publication, reducing synchronization contention and avoiding stalls caused by producer-consumer timing.

Triple buffering therefore provides a more flexible synchronization mechanism for workloads in which rendering and data processing run asynchronously and at different rates.
# Integrating the GLSession Lifecycle into Android

## Overview

**Important:** This approach works only when the application has a single `MainActivity` and all screens are implemented as fragments.

`GlSession` is responsible for managing the lifecycle of OpenGL resources and coordinating the modules required for GL operations. It provides a centralized mechanism for initializing, managing, and releasing resources.

The session exposes the current OpenGL context status, the maximum available texture size, surface attachment and detachment operations, and configuration for repeatable off-render-thread tasks.

## Lifecycle Management

The [GlSession](cellular-engine/gl/session/api/src/main/java/com/calmperson/gl/session/api/GlSession.kt) lifecycle is tied directly to the lifecycle of [MainActivity](app/src/main/java/com/calmperson/cellularautomaton/MainActivity.kt):

- **`MainActivity.onCreate()`** — initializes the session by calling `GlSession.onCreate()`.
- **`MainActivity.onDestroy()`** — releases the session by calling `GlSession.onDestroy()`.

This ensures that module resources are initialized and released in a predictable manner, following the lifecycle of the main activity.

## Module Architecture

Each fragment should have its own dedicated [GlSessionModule](cellular-engine/gl/session/api/src/main/java/com/calmperson/gl/session/api/GlSessionModule.kt). A module encapsulates the implementation details required by its corresponding screen, such as:

- OpenGL renderers and rendering-related resources.
- Classes responsible for off-render-thread computations.
- Other resources and components specific to the fragment's functionality.

The `GlSession` manages the lifecycle of these modules and their resources, while each module remains responsible for its own implementation details.

This separation keeps the session focused on lifecycle management and prevents rendering or computation logic from leaking into the central lifecycle coordinator.

## Fail-First Architecture

This design supports a **fail-first approach**: when a managed error occurs or a configuration change requires a complete reset, the application calls `MainActivity.recreate()`.

Recreating the activity provides a single, predictable recovery mechanism. The existing session and its resources are destroyed, and a new session is initialized as part of the activity's new lifecycle.

This approach simplifies the architecture by avoiding complex, distributed recovery logic and making the application's state transitions easier to control and reason about.

## Example Scenarios

### SpatialGrid Canvas Resizing

When the dimensions of the [SpatialGrid](cellular-engine/spatial-grid/impl/src/main/java/com/calmperson/spatial_grid/impl/context/grid/SpatialGridImpl.kt) canvas change in a way that requires full reinitialization, the application recreates `MainActivity`.

The existing GL session is discarded, and a new session is initialized with the updated configuration. This ensures that resources are rebuilt consistently rather than relying on potentially fragile, incremental updates.

### OpenGL ES Context Loss

If the OpenGL ES rendering context is lost or becomes corrupted, the application triggers the same recovery mechanism.

`MainActivity` is recreated, the existing session is destroyed, and a new session is initialized from scratch. This allows the application to rebuild its rendering resources in a clean and controlled state.

## Summary

The `GlSession` lifecycle architecture establishes a clear separation of responsibilities:

- `MainActivity` owns the overall session lifecycle.
- `GlSession` coordinates resource and module lifecycle management.
- Each fragment has a dedicated module containing its rendering and computation logic.
- Managed errors and configuration changes that require a full reset are handled by recreating `MainActivity`.

The key principle is to **prefer complete, predictable reinitialization over complex recovery of partially invalid state**. This makes the application easier to maintain, test, and reason about, provided that it uses a single-activity architecture with fragment-based screens.



## Tech Stack

- **Kotlin**
- **Android SDK / AndroidX**
- **Android Views / Material Components**
- **OpenGL ES**
- **Kotlin Coroutines**
- **Kotlin Serialization**
- **Room**
- **MMKV**
- **Hilt / Dagger**
- **ANTLR4 / ANTLR4 C3**
- **Fastutil**
- **Markwon**
- **MPAndroidChart**
- **tinylog**

## Project Status

The project has reached a subjectively functional state. During development, several components that had remained unchanged for an extended period have undergone multiple rounds of empirical testing and refinement.

The project is not fully covered by tests and is **not production-ready**.

## Known Issues

A known issue where SurfaceView may crash due to an `Assertion failed: !glInterface.get()` error. It occurs rarely and may be related to frequent restarts of the debug build.

