# Игра «Найди свой ОКВЭД по номеру телефона»

## Требования
- Java 17+
- Maven 3.8+

## Документация
Код комментируется в стиле Javadoc.

## Запуск

1) Собрать:
```bash
mvn -q -DskipTests package

2) Запустить :

java -jar target/okved-phone-game-1.0.0.jar "+7 (999) 123-45-67" --url=https://github.com/bergstar/testcase/blob/master/okved.json
```