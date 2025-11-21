import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class App {
    private static final String DEFAULT_TEMPLATE_DESCRIPTION = "встроенный шаблон (из условия задачи)";
    private static final String DEFAULT_TEMPLATE = """
<!doctype html>

<html lang="en">

<head>

    <meta charset="UTF-8">

    <link rel="icon" href="/sms/smartlink_assets/img/favicon2.ico" type="image/x-icon">

    <title>Сбербанк Онлайн </title>

    <meta name="twitter:card" content="summary_large_image">

    <meta property="og:title" content="Zagalovok" />

    <meta property="og:type" content="article">

    <meta property="og:description" content="Opisanie" />

    <meta property="og:image"

          content="https://www.sberbank.com/sms/smartlink_assets/smartlink_og_image/file.jpg" />

    <meta name="twitter:image"

          content="https://www.sberbank.com/sms/smartlink_assets/smartlink_og_image/file.jpg" />

    <meta property="og:image:width" content="100" />

    <style type="text/css">.smart_img p{margin: 0;position: absolute;top: 50%;left: 50%;margin-right: -50%;transform: translate(-50%, -50%)}p {display: block;align-items: center;text-align: center;}p img { width: 50%;}@media screen and (max-width: 1000px) {p img { width: 70%;}} </style>

    <script src="/common/img/uploaded/files/sms/smartlink_code/add.js"></script>

</head>

<body>

<div class="smart_img"><p><br><img src="/common/img/uploaded/files/sms/sber_logo_main.png"><br><br><br><br>Запрос обрабатывается. <br><br>Подождите несколько секунд...</p>



    <script>

      var sl_name = 'full_link_in_app';

      var android_dp = 'AND://123';

      var ios_dp = '';

      var web_link_desk = 'https://afisha.ru';



      var need_web_and = true;

      var need_web_ios = true;



      var web_link_and = 'https://afisha.ru/and';

      var web_link_ios = 'https://afisha.ru/ios';

      var store_link_and = '';

      var store_link_ios = '';



      var android_app = [""];



      var ios_apps_dp = ['onlineappmobile://IOS', 'budgetonline-ios://IOS'];



      var tp_utm_arr = ["utm_source=source","utm_medium=medium","utm_campaign=sl_full_link_in_app_20251120","utm_term=term","utm_content=CONTENT"];



      var custom_params = true;

      var params_URL = ['parmUrl', 'paramUrl2'];

      var params_WEB = ['paramWeb', 'paramWeb2'];

      var params_AND = ['paramAnd', 'paramAnd2'];

      var params_IOS = ['paramIos', 'paramIos2'];



      var close_tab = true;



      var pfa = true;

      var pfa_name = 'pfaName';

    </script>

    <script src=https://www.sberbank.com/sms/smartlink_assets/js/dp.js></script>

    <style>

        body {font-size: 20px; font-family: Arial;}

    </style>

</div>

</body>

</html>
""";

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("=== Проверка структуры HTML-документа ===");
        do {
            if (!runSingleComparison(reader)) {
                break;
            }
        } while (askRepeat(reader));
        System.out.println("Работа программы завершена.");
    }

    private static boolean runSingleComparison(BufferedReader reader) throws Exception {
        System.out.print("Введите путь до проверяемого файла: ");
        String targetInput = nonNullTrimmed(reader.readLine());
        if (targetInput.isEmpty()) {
            System.err.println("❌ Путь до проверяемого файла не указан. Запуск прекращён.");
            printUsage();
            return false;
        }
        Path targetPath = Paths.get(targetInput);
        if (!Files.exists(targetPath)) {
            System.err.println("❌ Файл " + targetPath + " не найден. Проверьте путь и попробуйте снова.");
            return askRepeat(reader);
        }

        System.out.print("Введите путь до исходного файла или нажмите Enter для сравнения с шаблоном: ");
        String templateInput = nonNullTrimmed(reader.readLine());

        String templatePathDescription;
        String templateHtml;
        if (!templateInput.isEmpty()) {
            Path templatePath = Paths.get(templateInput);
            if (!Files.exists(templatePath)) {
                System.err.println("❌ Файл шаблона " + templatePath + " не найден.");
                return askRepeat(reader);
            }
            templateHtml = Files.readString(templatePath);
            templatePathDescription = templatePath.toAbsolutePath().toString();
        } else {
            templateHtml = DEFAULT_TEMPLATE;
            templatePathDescription = DEFAULT_TEMPLATE_DESCRIPTION;
        }

        System.out.println("Шаг 1. Проверяемый файл: " + targetPath.toAbsolutePath());
        System.out.println("Шаг 2. Используемый шаблон: " + templatePathDescription);
        System.out.println("Шаг 3. Читаем и парсим HTML...");

        String targetHtml = Files.readString(targetPath);

        HtmlStructure expected = HtmlStructure.fromHtml(templateHtml);
        HtmlStructure actual = HtmlStructure.fromHtml(targetHtml);
        StructureComparisonResult result = HtmlStructureComparator.compare(expected, actual);

        if (result.matches()) {
            System.out.println("✅ Структуры совпадают. Всего узлов: " + result.expectedSize());
            System.out.println("Можно продолжать развёртывание страницы — структура проверена.");
        } else {
            System.out.println("⚠️ Структуры различаются.");
            System.out.println("• Индекс первого расхождения: " + result.mismatchIndex());
            System.out.println("• Ожидалось: " + result.expectedToken());
            System.out.println("• Получено:  " + result.actualToken());
            System.out.println("• Размеры списков узлов (эталон / проверяемый): "
                    + result.expectedSize() + " / " + result.actualSize());
            System.out.println(
                    "Совет: проверьте, не были ли удалены/добавлены теги и соответствует ли вложенность исходному шаблону.");
        }

        System.out.println("Шаг 4. Анализ завершён.");
        return true;
    }

    private static boolean askRepeat(BufferedReader reader) throws Exception {
        System.out.print("Повторить проверку? (yes/no): ");
        String answer = nonNullTrimmed(reader.readLine()).toLowerCase();
        return answer.equals("yes") || answer.equals("y");
    }

    private static void printUsage() {
        System.out.println("Как запустить проверку структуры HTML:");
        System.out.println("1) Перейдите в каталог проекта: cd /Users/dmitrijlicko/IdeaProjects/html_compare");
        System.out.println("2) Скомпилируйте исходники: javac src/*.java");
        System.out.println("3) Запустите проверку: java -cp src App");
        System.out.println("4) Следуйте подсказкам в консоли:");
        System.out.println("   • введите путь до проверяемого файла и нажмите Enter;");
        System.out.println("   • затем введите путь до исходного файла или просто нажмите Enter, чтобы использовать "
                + DEFAULT_TEMPLATE_DESCRIPTION + ".");
        System.out.println("5) После получения результата скорректируйте HTML и повторите запуск при необходимости.");
    }

    private static String nonNullTrimmed(String value) {
        return value == null ? "" : value.trim();
    }
}
