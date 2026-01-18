# ClimbableBlocks

Make any block climbable with smooth, professional physics. Whether it's chains, end rods, or just a decorative wall, ClimbableBlocks turns them into functional ladders with pixel-perfect detection.

### Features
* **Custom Registry:** Tag any material as climbable with a single command.
* **Physics Styles:** Choose how blocks behave (Circular for thin rods, Flat or Ladder for surfaces).
* **Smooth Controls:** Intuitive vertical movement based on where you look and move.
* **Smart Latch:** Automatic boost at the top of climbs to help you step onto the floor.
* **Fall Protection:** Built-in fall damage prevention while climbing.

### Climbing Styles
| Style | Behavior | Best For |
| :--- | :--- | :--- |
| **Circular** | Allows 360° movement around the block. | Chains, End Rods, Fences |
| **Flat** | Keeps you locked to a specific face. | Walls, Pillars, Wide blocks |
| **Ladder** | Classic ladder feel with tight collision. | Custom ladders, Grates |

### Controls
* **Up:** Move Forward while looking up, or Move Backward while looking down. (You can also jump into a block to start climbing).
* **Down:** Move Forward while looking down, or Move Backward while looking up.
* **Hold:** Sneak to stay perfectly still.
* **Slide:** Release all keys to slowly drift down.
* **Dismount:** Look away from the block and move forward to release your grip.

### Commands & Permissions
* `/climb tag <material> [style]` - Register a new climbable block.
* `/climb untag <material>` - Remove a block from the registry.
* `/climb list` - See all registered blocks.
* `/climb info <material>` - Check a block's style and radius.
* `/climb reload` - Reload config and data files.

**Permissions:**
* `climbable.climb` - Allows players to use the climbing mechanics (Default: true).
* `climbable.admin` - Access to all commands (Default: op).

### Configuration
Everything is tunable in `config.yml`:
* `climb-speed`: How fast you go up (Default: 0.2).
* `descend-speed`: How fast you go down (Default: 0.15).
* `horizontal-speed`: Your lateral speed while hanging (Default: 0.1).
* `require-permission`: Toggle whether players need the permission to climb.
