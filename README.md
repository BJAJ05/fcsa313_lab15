# Лаб 15 - B232270068 А.Баяржавхлан

Git workflow, PR review, CI. F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

Maven төсөл: энгийн тооны машин + гурван хаалгатай CI. Ганцаараа хийсэн.


## Туршилтын орчин

[results/versions.txt](results/versions.txt):

Java:
```
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-24.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-24.04.1-Ubuntu, mixed mode, sharing)
```

Maven:
```
Apache Maven 3.8.7
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.8.0-155-generic", arch: "amd64", family: "unix"
```

OpenJDK 21 + Maven 3.8.7 орчинд ажиллуулахын тулд starter-ийг зассан (`ad443fe`):

- `pom.xml`: `maven.compiler.release` 17 → 21, `maven-compiler-plugin` 3.13.0. Maven 3.8.7-ийн анхдагч `maven-compiler-plugin` 3.1 нь `release`-ийг үл тоож `-source 5`-аар хөрвүүлдэг тул JDK 21 дээр "Source option 5 is no longer supported" гэж унадаг.
- `.github/workflows/ci.yml`: `java-version` '17' → '21'. JDK 17 нь `release 21`-ийг хөрвүүлж чадахгүй.
- Checkstyle 3.3.1, Surefire 3.2.5, JaCoCo 0.8.12-ийг өөрчлөөгүй.

`results/` доторх гаралтыг ANSI escape sequence-гүй байлгахын тулд `mvn -B` (batch mode) ашигласан. Бүх build-ийг `clean`-тэй ажиллуулсан:
```bash
java -version 2>&1 | tee results/versions.txt && mvn -B -version 2>&1 | tee -a results/versions.txt
mvn -B clean verify 2>&1 | tee results/mvn-verify-start.txt
```

Эхлэлийн build ([results/mvn-verify-start.txt](results/mvn-verify-start.txt)):
```
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```


## CI-ийн хаалганууд (`mvn -B verify`)

1. **Checkstyle** — кодын хэв маяг (`checkstyle.xml`), зөрчил байвал шууд улаан
2. **Surefire** — нэгжийн тестүүд, нэг ч тест унавал улаан
3. **JaCoCo** — шугамын хамралт **80%-иас доош** бол улаан

### Локал ажиллуулах

```bash
mvn verify
```

### Ажлын урсгал

Шууд `main`-д push хийхгүй! Feature branch -> PR -> review -> CI ногоон -> merge. PR бүрийг [review-checklist.md](review-checklist.md)-ээр шалгана.


## AI ашиглалт

Ашигласан AI: Claude Opus 5.5 (Claude Code).

| Ажил    | AI хийсэн                                                                                                     | Би хийсэн                                                                                 |
| ------- | ------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- |
| Хэсэг 2 | `multiply`, `divide`, 9 тест, `results/mvn-verify-pr1.txt`, PR тайлбарын ноорог                               | Javadoc-ийн хэлбэрийг зассан, PR нээсэн                                                   |
| Хэсэг 3 | Өмнөх контекстгүй тусдаа session-д PR-ыг review хийсэн ([review-ai.md](review-ai.md)), зарим хариултын ноорог | 2 олдвороо өөрөө бичсэн, AI-ийн олдвор бүрийн шийдвэрийг гаргаж, бүх сэтгэгдэлд хариулсан |
| Хэсэг 4 | `percentOf`-ийн 3 алхмын код, тест, `results/pr2-*.txt`, PR тайлбарын ноорог                                  | Commit, push хийж, CI-ийн улаан, ногоон төлөвийг шалгаад merge хийсэн                     |
| Тайлан  | `results/` ба PR-уудын тоонд тулгуурласан README-ийн ноорог                                                   | Ноорогийг хянаж баталсан                                                                  |


## Хэсэг 1: Хамгаалагдсан main

Ruleset `protect-main` (Settings → Rules → Rulesets):

- Enforcement: Active
- Bypass list: хоосон ("This ruleset cannot be bypassed")
- Target: default branch (`main`)
- Restrict deletions
- Block force pushes
- Require a pull request before merging: Required approvals = 0 (ганцаараа учир 0)
- Require status checks to pass: `build` (GitHub Actions), Require branches to be up to date before merging

`main` руу шууд push хийж үзсэн ([results/direct-push-rejected.txt](results/direct-push-rejected.txt)):
```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

Татгалзсаны дараа локал commit-ыг `git reset --hard origin/main`-ээр буцаасан.


## Хэсэг 2: PR #1, multiply ба divide

- PR: [#1 feat: multiply and divide with tests](https://github.com/BJAJ05/fcsa313_lab15/pull/1)
- `multiply(a, b)`: `a * b`
- `divide(a, b)`: `b == 0` үед `IllegalArgumentException("0-д хуваах боломжгүй")`, бусад үед 0 руу таслагдах бүхэл хуваалт.
- CI `build`: 2 commit-д хоёулаа success.

| Тест                        | Оролт → хүлээгдэх үр дүн            | Ангилал (BVA)              |
| --------------------------- | ----------------------------------- | -------------------------- |
| `multiplyPositive`          | (3, 4) → 12                         | эерэг × эерэг              |
| `multiplyByZero`            | (7, 0) → 0, (0, -5) → 0             | 0 (хоёр талаас)            |
| `multiplyNegative`          | (-3, 4) → -12                       | сөрөг × эерэг              |
| `multiplyTwoNegatives`      | (-3, -4) → 12                       | сөрөг × сөрөг              |
| `divideExact`               | (10, 2) → 5                         | үлдэгдэлгүй                |
| `divideTruncatesTowardZero` | (-7, 2) → -3, (7, 2) → 3            | таслагдах хуваалт          |
| `divideNegativeDivisor`     | (9, -3) → -3                        | сөрөг хуваагч              |
| `divideZeroDividend`        | (0, 5) → 0                          | хуваагдагч 0               |
| `divideByZeroThrows`        | (5, 0) → `IllegalArgumentException` | хуваагч 0 (`assertThrows`) |

[results/mvn-verify-pr1.txt](results/mvn-verify-pr1.txt):
```
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```


## Хэсэг 3: Review

- PR #1-ийг 2026-12-19 01:01-д нээгээд 17 цаг орчмын дараа (18:00 орчим) [review-checklist.md](review-checklist.md)-ийн 6 чиглэлээр өөрөө review хийж, 2 inline сэтгэгдэл бичсэн.
- AI review: Claude-д өмнөх контекстгүй тусдаа session-д PR-ын тайлбар, diff, мөрийн дугаартай файлууд, checklist, CI-ийн үр дүнг өгч review хийлгэсэн. Гаралт засваргүйгээр: [review-ai.md](review-ai.md). AI-ийн олдвор бүрийн шийдвэрийг тухайн мөр дээр inline сэтгэгдлээр бичсэн.

| Олдвор                                                                                                               | Checklist-ийн чиглэл | Авторын хариу                                                                                                                                              |
| -------------------------------------------------------------------------------------------------------------------- | -------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Өөрийн 1, `Calculator.java:24`: "MAX утгуудад энэ функц хэрхэн ажиллах вэ?" (`multiply(Integer.MAX_VALUE, 2) == -2`) | Зөв байдал           | Няцаасан: `add`, `subtract`-д ч ижил overflow бий тул энэ асуудлыг бүх үйлдэлд тусдаа PR-аар шийднэ.                                                       |
| Өөрийн 2, `Calculator.java:36`: "Параметрийн нэрийг илүү тодорхой болгох шаардлагатай юу?"                           | Уншигдах байдал      | Няцаасан: бусад функцийн параметрүүд `a, b` нэртэй, хуваалтыг `a/b` дарааллаар бичдэг, Javadoc-д `b == 0` үед алдаа шиднэ гэж бичсэн.                      |
| AI-1, `Calculator.java:24`: `multiply` нь `int` overflow-ийг чимээгүй wrap хийдэг                                    | Зөв байдал, Тестүүд  | Няцаасан: өөрийн 1-р олдвортой ижил үндэслэлээр.                                                                                                           |
| AI-2, `Calculator.java:40`: `divide(Integer.MIN_VALUE, -1)` нь `Integer.MIN_VALUE` буцаадаг                          | Зөв байдал           | Няцаасан: Java-гийн бүхэл хуваалтын тодорхойлогдсон зан төлөв (JLS §15.17.2), бусад үйлдлийн overflow-той ижил ангилал тул хамтад нь шийднэ.               |
| AI-3, `CalculatorTest.java:90`: `assertThrows` exception-ий мессежийг шалгадаггүй                                    | Тестүүд              | Няцаасан: шаардлага 0-д хуваахад `IllegalArgumentException` шидэхийг `assertThrows`-оор шалгахыг заасан. Мессежийг шалгавал текстийн засварт тест эвдэрнэ. |
| AI-4, PR / `results/direct-push-rejected.txt`: `feat` commit-д нотолгооны файлууд орсон ч commit мессежид дурдаагүй  | Процесс              | Няцаасан: файлуудын зорилгыг PR-ын тайлбарт бичсэн.                                                                                                        |

Өөрийн 1-р олдвор ба AI-1 нь ижил асуудал (overflow). AI-2, AI-3 нь миний олоогүй олдвор. Харин миний 2-р олдвор (параметрийн нэр)-ийг AI асуудал гэж үзээгүй. Бүх олдворыг үндэслэлтэйгээр няцаасан тул PR #1-ийн кодыг өөрчлөөгүй. Review-ийн дараа зөвхөн [review-ai.md](review-ai.md)-г commit хийсэн (`8ada541`). Required approvals = 0 тул CI ногоон болсны дараа squash merge хийсэн.


## Хэсэг 4: PR #2, улаан CI-ийг зориуд үзэх

- PR: [#2 feat: percentOf](https://github.com/BJAJ05/fcsa313_lab15/pull/2)
- PR-ын commit бүрийн CI `build`-ийн үр дүн PR-ын Checks-д хадгалагдсан.

| Commit № | Өөрчлөлт                                              | CI `build`           | Локал гаралт                                                 |
| -------- | ----------------------------------------------------- | -------------------- | ------------------------------------------------------------ |
| 1        | Лабын муу хувилбар `Percent_Of`                       | failure (Checkstyle) | [results/pr2-1-checkstyle.txt](results/pr2-1-checkstyle.txt) |
| 2        | `percentOf`: нэр, `{}` хаалт, операторын зай. Тестгүй | failure (JaCoCo)     | [results/pr2-2-coverage.txt](results/pr2-2-coverage.txt)     |
| 3        | `percentOf`-ийн 3 тест (`b == 0` салааг оролцуулан)   | success              | [results/pr2-3-green.txt](results/pr2-3-green.txt)           |

1-р commit: Checkstyle улаан

```
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[43,19] (naming) MethodName: Name 'Percent_Of' must match pattern '^[a-z][a-zA-Z0-9]*$'.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[44,9] (blocks) NeedBraces: 'if' construct must use '{}'s.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[45,17] (whitespace) WhitespaceAround: '*' is not followed by whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[45,17] (whitespace) WhitespaceAround: '*' is not preceded with whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[45,23] (whitespace) WhitespaceAround: '/' is not followed by whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[45,23] (whitespace) WhitespaceAround: '/' is not preceded with whitespace.
[INFO] BUILD FAILURE
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-checkstyle-plugin:3.3.1:check (checkstyle-check) on project lab15-review-ci: You have 6 Checkstyle violations. -> [Help 1]
```

2-р commit: JaCoCo улаан

```
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[WARNING] Rule violated for bundle lab15-review-ci: lines covered ratio is 0.70, but expected minimum is 0.80
[INFO] BUILD FAILURE
[ERROR] Failed to execute goal org.jacoco:jacoco-maven-plugin:0.8.12:check (coverage-check) on project lab15-review-ci: Coverage checks have not been met. See log for details. -> [Help 1]
```

`percentOf`-ийн 3 мөр (`if (b == 0)`, `return 0;`, `return a * 100.0 / b;`) ямар ч тестэд ажиллаагүй тул `Calculator`-ийн 10 мөрөөс 7 нь хамрагдсан (0.70).

3-р commit: ногоон

| Тест                                  | Оролт → хүлээгдэх үр дүн |
| ------------------------------------- | ------------------------ |
| `percentOfBasic`                      | (1, 4) → 25.0            |
| `percentOfOverHundred`                | (3, 2) → 150.0           |
| `percentOfZeroDenominatorReturnsZero` | (5, 0) → 0.0             |

`double` утгыг `1e-9` delta-тай харьцуулсан.

```
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```

Эхний логт JaCoCo яагаад гараагүй вэ? (Maven lifecycle):

`mvn verify` нь lifecycle-ийн шатуудыг validate → initialize → compile → test → package → verify дарааллаар ажиллуулж, аль нэг шат унавал build тэр дор зогсдог.

`pom.xml`-д Checkstyle-ийн `check` goal хамгийн эхний `validate` шатанд холбогдсон бол JaCoCo-гийн `prepare-agent` нь `initialize`, `report` ба `check` нь `verify` шатанд ажилладаг. Тиймээс 1-р commit дээр Checkstyle `validate` шатанд унаж, хөрвүүлэлт, тест, JaCoCo огт ажиллаагүй: [results/pr2-1-checkstyle.txt](results/pr2-1-checkstyle.txt)-д зөвхөн `maven-clean-plugin`, `maven-checkstyle-plugin` хоёр ажилласан.

2-р commit дээр Checkstyle давсан тул compile, surefire, jar, `jacoco:report` бүгд ажиллаж, хамгийн сүүлийн `verify` шатны `jacoco:check` дээр унасан ([results/pr2-2-coverage.txt](results/pr2-2-coverage.txt)).



## Дүгнэлт

Review-ээр CI барьж чадахгүй зүйлсийг олсон. `multiply(Integer.MAX_VALUE, 2) == -2` overflow, `divide(Integer.MIN_VALUE, -1)`, exception-ий мессежийг шалгаагүй тест зэрэг нь бүгд CI ногоон, хамралт 100% байхад илэрсэн, учир нь тестүүд эдгээр зааг утгыг огт хөндөөгүй байсан. Харин CI хүний нүдэнд амархан алдагддаг механик зүйлсийг (6 Checkstyle зөрчил, тестгүй 3 мөр, 0.70 < 0.80) барьж, засагдах хүртэл merge товчийг түгжсэн.

Review-ийн олдвор бүрийг заавал засах биш, засах эсвэл үндэслэлтэйгээр няцаах шийдвэр гаргах ёстойг сурсан. Миний 2 олдвороос гадна AI миний анзаараагүй 2 олдвор (AI-2, AI-3) гаргасан нь ганцаараа ажиллахад хоёр дахь нүд хэрэгтэйг харуулсан. "Жижиг PR, түргэн эргэлт" зарчим батлагдсан: PR #2-ын commit бүр хэдхэн мөр өөрчилсөн тул улаан CI бүр яг аль хаалга, ямар шалтгаанаар унасныг шууд харуулж, PR нээснээс merge хүртэл 30 хүрэхгүй минут болсон.

`main` branch хамгаалалт, PR, CI gate процессыг зарим багийн төслүүддээ хэрэглэж байгаа. "Яаралтай" гэсэн шалтгаанаар дүрэм зөрчигдөхөөс платформ өөрөө хамгаалдаг нь багаар ажиллахад чухал гэж үзэж байна.
