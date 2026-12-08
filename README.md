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
[1mApache Maven 3.9.9[m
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
