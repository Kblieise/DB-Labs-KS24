# Лабораторна робота №6 — Реляційна алгебра (Варіант 10: «Розклад занять»)

**Студент:** Маханько Владислав Вадимович, група КС-24  
**Репозиторій:** https://github.com/Kblieise/DB-Labs-KS24

## 1. Вербальна модель предметної області
Інформаційна система «Розклад занять» зберігає дані про групи студентів, аудиторії (номер, тип, корпус), викладачів (анкетні дані, кафедра, посада, науковий ступінь, види занять) та розклад пар. Лекції проводяться для цілого потоку в одній аудиторії, кожне заняття веде один викладач, групи не діляться між різними аудиторіями.

## 2. ER-діаграма (5NF з ЛР №5)
![ER-діаграма 5NF](lab5_v2_iter10_5nf.png)

## 3. Запити мовою реляційної алгебри
```text
=== ЛР №6 — Запити реляційної алгебри (Варіант 10) ===

--- ЧАСТИНА 1: БД «Постачання» (S, P, J, SPJ) ---
1. SPJ
2. ((((S WHERE SNAME='Костенко' OR SNAME='Сосюра') JOIN (SPJ WHERE QTY > 100)) [P#]) JOIN P) [PNAME]
3. P [P#, WEIGHT]
4. P WHERE CITY = 'Харків'
5. S [STATUS]
6. (P WHERE WEIGHT > 100) [PNAME]
7. (((SPJ WHERE J# = 'J1') [S#]) JOIN S) [SNAME]
8. ((((P WHERE CITY = 'Харків') JOIN SPJ) [S#]) JOIN S) [SNAME]
9. ((P WHERE CITY = 'Київ') JOIN SPJ) [J#] UNION ((S WHERE CITY = 'Київ') JOIN SPJ) [J#]

--- ЧАСТИНА 2: БД «Розклад занять» (Варіант 10, 5NF) ---
Запит А (Розклад групи КС-24):
T1 := Group WHERE GroupNumber = 'КС-24'
T2 := T1 JOIN ScheduleGroup JOIN Schedule JOIN Subject JOIN Teacher JOIN Classroom JOIN LessonType
Result := T2 [DayOfWeek, PairNumber, SubjectName, TypeName, LastName, RoomNumber]

Запит Б (Вільні аудиторії того ж типу на Day=2, Pair=3):
T1 := (Classroom WHERE RoomNumber = '305') [RoomTypeID]
T2 := (Classroom JOIN T1) [RoomID]
T3 := (Schedule WHERE DayOfWeek = 2 AND PairNumber = 3) [RoomID]
Result := ((T2 MINUS T3) JOIN Classroom) [RoomNumber, BuildingID]

```
