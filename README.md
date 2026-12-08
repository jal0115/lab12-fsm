# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

- Хичээл: F.CSA313
- Оюутан: Г. Лувсанжал
- Оюутны код: B242270016
- Үйлдлийн систем: Debian GNU/Linux 13

## Ажлын орчин

### Java
```text
java version "23.0.1" 2024-10-15
Java(TM) SE Runtime Environment (build 23.0.1+11-39)
Java HotSpot(TM) 64-Bit Server VM (build 23.0.1+11-39, mixed mode, sharing)
```
### Maven
```text
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 23.0.1, vendor: Oracle Corporation, runtime: /usr/lib/jvm/jdk-23
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.12.117+deb13-amd64", arch: "amd64", family: "unix"
```

## Зорилго

Бохь зарагч машины FSM загварыг Mermaid-аар дүрслэх,
шилжилтийн 100% хамралттай тест бичих, model checker
ашиглан инвариантуудыг шалгаж, илэрсэн алдааг засах.

## Хэсэг A — FSM диаграм

### Төлөвүүд

- IDLE — бохь байгаа боловч зоос хийгээгүй.
- READY — зоос хийсэн, бохь авахад бэлэн.
- SOLD_OUT — бохь дууссан.

### Төлөвийн диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / accept coin (true)
    IDLE --> IDLE : ejectCoin / ignore (false)
    IDLE --> IDLE : turnCrank / ignore (false)
    IDLE --> IDLE : refill(n) [n > 0] / add gumballs (true)

    READY --> READY : insertCoin / reject coin (false)
    READY --> IDLE : ejectCoin / return coin (true)
    READY --> IDLE : turnCrank [gumballs > 1] / dispense (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense (true)
    READY --> READY : refill(n) [n > 0] / add gumballs (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / reject coin (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / ignore (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / ignore (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / add gumballs (true)
```

Нийт 13 үндсэн шилжилт, 2 эхлэлийн шилжилттэй.

- IDLE: 4 шилжилт
- READY: 5 шилжилт
- SOLD_OUT: 4 шилжилт

refill(n) үйлдэлд n <= 0 бол false буцааж,
машины төлөв болон бохины үлдэгдлийг өөрчлөхгүй.

### Инвариантууд

- I1: gumballs >= 0
- I2: (state == SOLD_OUT) == (gumballs == 0)
- I3: hasCoin == (state == READY)

I1: Бохины үлдэгдэл сөрөг байж болохгүй.

I2: Бохь дууссан үед л SOLD_OUT төлөвт байна.

I3: READY төлөвт байгаа үед л машин зоостой байна.

## Хэсэг B — Шилжилтийн 100% хамралттай тест

### Шилжилтийн хүснэгт

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 1 | Эхлэл | Constructor | n > 0 | IDLE | initialIdle |
| 2 | Эхлэл | Constructor | n == 0 | SOLD_OUT | initialSoldOut |
| 3 | IDLE | insertCoin | - | READY | idleInsertCoin |
| 4 | IDLE | ejectCoin | - | IDLE | idleEjectCoin |
| 5 | IDLE | turnCrank | - | IDLE | idleTurnCrank |
| 6 | IDLE | refill | n > 0 | IDLE | idleRefill |
| 7 | READY | insertCoin | - | READY | readyInsertCoin |
| 8 | READY | ejectCoin | - | IDLE | readyEjectCoin |
| 9 | READY | turnCrank | gumballs > 1 | IDLE | readyTurnCrankMultiple |
| 10 | READY | turnCrank | gumballs == 1 | SOLD_OUT | readyTurnCrankLast |
| 11 | READY | refill | n > 0 | READY | readyRefill |
| 12 | SOLD_OUT | insertCoin | - | SOLD_OUT | soldOutInsertCoin |
| 13 | SOLD_OUT | ejectCoin | - | SOLD_OUT | soldOutEjectCoin |
| 14 | SOLD_OUT | turnCrank | - | SOLD_OUT | soldOutTurnCrank |
| 15 | SOLD_OUT | refill | n > 0 | IDLE | soldOutRefill |
| 16 | Дурын төлөв | refill | n <= 0 | Өөрчлөлтгүй | invalidRefill |

### Шилжилтийн хамралт

- IDLE: 4/4
- READY: 5/5
- SOLD_OUT: 4/4
- Эхлэлийн төлөв: 2/2
- Буруу refill утга: 1 тест
- Үндсэн шилжилтийн хамралт: 13/13 = 100%

### Тестийн үр дүн

| Үзүүлэлт | Үр дүн |
|---|---:|
| Tests run | 16 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

BUILD SUCCESS

Тестийн бүтэн гаралт: [mvn-test-B.txt](results/mvn-test-B.txt)

### Юуг баталсан, юуг баталж чадаагүй вэ?

Бүх тест амжилттай болсон нь сонгосон оролтууд дээр
13 шилжилт хүлээгдэж буй төлөв, буцаах утга болон
бохины тоогоороо спецификацитай тохирч байгааг харуулсан.
Гэхдээ шилжилтийн 100% хамралт нь бүх боломжит үйлдлийн
дараалал болон инвариантууд зөв байгааг батлахгүй.
Тухайлбал, эдгээр тестэд hasCoin талбарын утгыг
тусгайлан шалгаагүй.

## Хэсэг C — Мини bounded model checker

### Хайлтын арга

ExplorerTest нь рекурс ашиглан дөрвөн үйлдлийн бүх боломжит
дарааллыг гүн 0-ээс 5 хүртэл үүсгэнэ.

Үйлдлүүд:

- insertCoin()
- ejectCoin()
- turnCrank()
- refill(2)

Эхний бохины тоо: 0, 1, 3.

Дараалал бүрийг шинэ GumballMachine объект дээр ажиллуулж,
I1, I2, I3 инвариантуудыг шалгана.

Гүнийг дарааллаар өсгөж хайдаг тул хамгийн эхэнд
олдсон зөрчил нь хамгийн богино сөрөг жишээ болно.

### Шалгах дарааллын тоо

| Гүн | Дарааллын тоо |
|---|---:|
| 0 | 3 |
| 1 | 12 |
| 2 | 48 |
| 3 | 192 |
| 4 | 768 |
| 5 | 3072 |
| Нийт | 4095 |

### Checker-ийн үр дүн

| Үзүүлэлт | Үр дүн |
|---|---:|
| Шалгасан дараалал | 4095 |
| Зөрчилтэй дараалал | 196 |
| Зөрчилгүй дараалал | 3899 |
| JUnit тестийн тоо | 1 |
| Failures | 1 |
| Errors | 0 |

BUILD FAILURE

Бүтэн гаралт: [checker-bug.txt](results/checker-bug.txt)

### Хамгийн богино сөрөг жишээ

- Эхний бохины тоо: 1
- Дараалал: insertCoin -> turnCrank
- Дарааллын урт: 2
- Зөрчигдсөн инвариант: I3

| Үйлдэл | Төлөв | gumballs | hasCoin |
|---|---|---:|---|
| Эхлэл | IDLE | 1 | false |
| insertCoin | READY | 1 | true |
| turnCrank | SOLD_OUT | 0 | true |

Сүүлийн бохийг гаргасны дараа машин SOLD_OUT төлөвт
шилжсэн боловч hasCoin утга true хэвээр үлдсэн.
Иймээс I3 инвариант зөрчигдсөн.

### Хэсэг B яагаад алдааг илрүүлээгүй вэ?

readyTurnCrankLast тест нь очих төлөв, буцаах утга,
үлдсэн болон гаргасан бохины тоог шалгасан.
Гэвч hasCoin талбарын утгыг шалгаагүй учраас
I3 инвариантын зөрчлийг илрүүлээгүй.
Model checker бүх богино дараалал дээр инвариантуудыг
шалгаснаар уг алдааг илрүүлсэн.

## Хэсэг D — Алдааг засах ба дахин баталгаажуулах

### D1 — Регресс тест

Model checker-ийн олсон хамгийн богино сөрөг жишээг
regressionLastGumballClearsCoin нэртэй JUnit тест болгож нэмсэн.

Эхний бохины тоо 1 байх үед insertCoin болон turnCrank
үйлдлийг дараалан ажиллуулж, hasCoin утгыг шалгасан.

Алдааг илрүүлсэн assert:

    assertFalse(m.hasCoin());

Засварын өмнөх үр дүн:

| Үзүүлэлт | Үр дүн |
|---|---:|
| Tests run | 17 |
| Failures | 1 |
| Errors | 0 |
| Skipped | 0 |

Хүлээсэн утга: false

Бодит утга: true

BUILD FAILURE

Бүтэн гаралт: [mvn-test-regression-red.txt](results/mvn-test-regression-red.txt)

Регресс тест нь үндсэн кодыг засахаас өмнө
алдааг дахин үүсгэж, I3 инвариант зөрчигдөж байгааг баталсан.

### D2 — Алдааг засах

Алдаа turnCrank() методод байсан. Сүүлийн бохийг
гаргаж SOLD_OUT төлөвт шилжихэд hasCoin талбарын
утгыг false болгох үйлдэл хийгдэхгүй байсан.

hasCoin = false мөрийг if нөхцөлийн гадна байрлуулснаар
бохь гаргах бүрд зоосны утга зөв шинэчлэгддэг болсон.

### Засварын diff

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..2426c01 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -58,17 +58,19 @@ public class GumballMachine {
 
     public boolean turnCrank() {
         if (state != State.READY) return false;
+
         gumballs--;
         dispensed++;
+        hasCoin = false;
+
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
         }
+
         return true;
     }
-
     public boolean refill(int n) {
         if (n <= 0) return false;
         gumballs += n;
```

### Засварын дараах model checker-ийн үр дүн

| Үзүүлэлт | Засварын өмнө | Засварын дараа |
|---|---:|---:|
| Шалгасан дараалал | 4095 | 4095 |
| Зөрчилтэй дараалал | 196 | 0 |
| Зөрчилгүй дараалал | 3899 | 4095 |
| Failures | 1 | 0 |

BUILD SUCCESS

Бүтэн гаралт: [checker-clean.txt](results/checker-clean.txt)

### Эцсийн тестийн үр дүн

| Үзүүлэлт | Үр дүн |
|---|---:|
| Шилжилтийн болон нэмэлт тест | 16 |
| Регресс тест | 1 |
| Model checker | 1 |
| Tests run | 18 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

BUILD SUCCESS

Бүтэн гаралт: [mvn-test-final.txt](results/mvn-test-final.txt)

Регресс тест засварын өмнө амжилтгүй байсан бол
засварын дараа амжилттай ажилласан.

### Bounded model checker бүрэн баталгаа мөн үү?

Гүн 5 хүртэл зөрчилгүй байгаа нь программ бүх нөхцөлд
алдаагүй гэсэн бүрэн баталгаа биш юм.
Учир нь зөвхөн сонгосон эхний утгууд, дөрвөн үйлдэл,
таван алхам хүртэлх дарааллыг шалгасан.
Үүнээс урт дараалал болон бусад оролтод алдаа гарах
боломжийг үгүйсгэхгүй.

## Дүгнэлт

Энэхүү лабораторийн ажлаар бохь зарагч машины төлөвийн
загварыг Mermaid ашиглан дүрсэлсэн.
Загварт суурилсан тестээр 13 үндсэн шилжилтийг бүрэн
хамруулж, нийт 16 тест амжилттай ажиллуулсан.
Гэвч шилжилтийн 100 хувийн хамралт нь программ
алдаагүй гэсэн баталгаа биш болохыг ойлгосон.
Bounded model checker ашиглан 4095 дарааллыг шалгахад
196 дараалалд инвариантын зөрчил илэрсэн.
Хамгийн богино сөрөг жишээг регресс тест болгон
бичиж, алдааг дахин үүсгэсэн.
Алдааг зассаны дараа 4095 дараалал зөрчилгүй болж,
нийт 18 тест амжилттай ажилласан.
Загварт суурилсан тест нь тодорхой шилжилтийн
үр дүнг шалгадаг бол model checker нь үйлдлийн
дарааллууд дээр инвариант хадгалагдаж буй эсэхийг шалгадаг.
TLA+ болон түүний TLC model checker нь энэ лабораторийн
Хэсэг C-г илүү өргөжүүлж, системийн формал загварын
боломжит төлөв, шилжилт, инвариантуудыг системтэй
шалгах боломж олгодог.

## Ажиллуулах заавар

Java 17 болон түүнээс дээш хувилбар, Maven шаардлагатай.

Бүх тестийг ажиллуулах:

    mvn clean test

Зөвхөн шилжилтийн болон регресс тест ажиллуулах:

    mvn test -Dtest=GumballMachineTest

Зөвхөн model checker ажиллуулах:

    mvn test -Dtest=ExplorerTest

## Нотолгооны файлууд

| Файл | Агуулга |
|---|---|
| [mvn-test-B.txt](results/mvn-test-B.txt) | Шилжилтийн 16 тест |
| [checker-bug.txt](results/checker-bug.txt) | Засварын өмнөх checker |
| [mvn-test-regression-red.txt](results/mvn-test-regression-red.txt) | Алдаа илрүүлсэн регресс тест |
| [checker-clean.txt](results/checker-clean.txt) | Засварын дараах checker |
| [mvn-test-final.txt](results/mvn-test-final.txt) | Эцсийн 18 тест |

