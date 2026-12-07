ПРОВЕРКИ

IntegrationCheck.java — интеграционная проверка на отдельной ПУСТОЙ базе
online_shop_test. Она создаёт тестовых пользователей, товары и заказы.
НЕ используйте пользовательскую internet_shop и не переименовывайте её.

Пример запуска через JDK 17+ из корня проекта, при установленном Maven:

mvn compile dependency:copy-dependencies
javac -encoding UTF-8 -cp target/classes -d target/test-classes checks/IntegrationCheck.java
java -cp "target/classes;target/test-classes;target/dependency/*" IntegrationCheck jdbc:postgresql://localhost:5432/online_shop_test postgres YOUR_TEST_PASSWORD

Перед повторным прогоном используйте новую пустую тестовую базу.
Не сохраняйте реальный пароль в скриптах или коммитах.
Для обычного запуска магазина эти проверки не требуются.

Проверяются регистрация, логин, CRUD, коллекции, стратегии, сохранение,
покупки, исторические цены, транзакционный rollback и конкурирующие покупки.
