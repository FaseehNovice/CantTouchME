# Can't Touch Me

A 2D boss-fight platformer built with Java Swing. Dodge falling asteroids and beat the boss before it beats you.

## Gameplay

The boss switches between four states: **patrol**, **leap**, **slam** and **vulnerable**. Its colour shows which one it is in. Hit it while it is vulnerable and get its HP bar down to zero to win.

## Controls

| Action | Keys |
|--------|------|
| Move | `A` / `D` or arrow keys |
| Jump (double jump allowed) | `Space` or `J` |
| Attack (slash) | `K`, aimed with `W` / arrow keys |
| Teleport | Click anywhere |
| Start / restart | `Enter` |

## Running

Open the `App` folder in NetBeans and run `app.App`, or build it with Ant:

```bash
cd App
ant run
```

## Credits

The character sprites are by Clembod (see `App/Assets/License.txt`).
