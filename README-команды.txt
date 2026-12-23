ЛР4. Вариант Б. Собственное приложение OrderStats
==================================================

Что в пакете
------------
Отчёт_ЛР4.docx    - отчёт о сборках Jenkins
project/          - исходники, тесты, Dockerfile, обёртка Gradle, контрольный CSV
Jenkinsfile       - конвейер варианта Б (Source -> Test -> Build -> Smoke)
docker-compose.yml- стенд стенда (name: my-lab-git)
result/           - журналы трёх сборок Jenkins и summary.txt
локальная-проверка.txt - вывод локальных тестов и запуска jar

Команды запуска
---------------
Из папки fxmart в Git Bash (Windows):

  bash lab.sh jenkins project/src/main/java/ru/bmstu/yabd/stats/OrderStats.java

Проверка сборки образа вручную:

  docker build --no-cache --progress=plain --target test -t my-lab:test ./project
  docker build -t my-lab:1 ./project
  docker run --rm my-lab:1

Ожидаемый вывод: orders=2 revenue=150.00

Внесение дефекта для второй сборки
----------------------------------
В project/src/main/java/ru/bmstu/yabd/stats/OrderStats.java (строка 93) заменить

  Collection<Order> unique = deduplicate(rows);

на

  Collection<Order> unique = rows;

Сохранить файл и нажать Enter в терминале со сценарием.
Ожидается FAILURE на тестах duplicateOrderIdIsCountedOnce
(expected: <2> but was: <3>, expected: <150.00> but was: <250.00>)
и rerunDoesNotChangeResult (expected: <2> but was: <3>).

После подтверждения сценарий сам делает git revert и запускает третью сборку.

Результат трёх сборок (result/summary.txt)
------------------------------------------
#2 3efa8167ebf2dccc01969a7890823e4dd6468991 SUCCESS
#3 5bddc07daec3c9e8008987c0168b69376d5d719e FAILURE
#4 05f4da8be77c83bd43d810732b67e75b7f3665b4 SUCCESS

Остановка и повторный запуск стенда
-----------------------------------
  docker compose stop
  bash lab.sh start
