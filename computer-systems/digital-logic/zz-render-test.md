# render test

1. dollar-backtick overline: $`\overline{A + B} = \overline{\overline{A} \cdot \overline{B}}`$

2. dollar overline: $\overline{A + B} = \overline{\overline{A} \cdot \overline{B}}$

3. display:

$$\overline{A + B} = \overline{\overline{A} \cdot \overline{B}}$$

4. bar: $`\bar{A}`$ and mathstrut $`\overline{\mathstrut A + B}`$

5. text: $`\overline{\text{A + B}}`$

6. combining every char: A̅ ̅+̅ ̅B̅ = A̅̅ ̅·̅ ̅B̅̅

7. combining no spaces: A̅+̅B̅ = (AB)̅

8. html: <span style="text-decoration: overline">A + B</span>

9. inline in table:

| x | y |
|---|---|
| NOT | $`\overline{A + A}`$ |
| AND | $$\overline{A + A}$$ |
