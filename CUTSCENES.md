# Кат-сцены в игре «ADDRESATUS INCOGNITUS»

Запустите play.bat и выберите «Новая игра». После находки паспорта появится первый выбор. Кнопка «Пропустить» открывает его сразу. Второй ролик запускается при переходе из news в 2nd meeting. Если загрузить сохранение в сцене с роликом, он начнётся заново.

| Сцена в assets/story.json | Файл относительно assets | Длительность |
| --- | --- | --- |
| park | video/park.webm | 15 с |
| 2nd meeting | video/arch.webm | 15 с |

## Как устроена основная сборка

1. В gradle.properties задана версия 1.3.4. В core/build.gradle подключён gdx-video, в lwjgl3 и android подключены соответствующие платформенные модули.
2. Story.java читает два дополнительных поля. Если их нет, игра использует прежние кадры или сразу выводит текст.
3. В AddressGame.java метод showScene сохраняет идентификатор сцены, останавливает старый звук и создаёт Movie. Пока идёт ролик, на сцене Scene2D видны только изображение и кнопка пропуска.
4. В Movie.java метод start создаёт плеер через VideoPlayerCreator, загружает WebM и запускает его. Метод frame обновляет декодер и возвращает текстуру. В updateMovie изображение вписывается в окно с сохранением пропорций. Отсчёт времени начинается с первого доступного кадра.
5. По истечении videoSeconds или при пропуске finishMovie освобождает плеер и вызывает renderMainScene. Если файл отсутствует или плеер не отдаёт кадры более пяти секунд, игра возвращается к прежнему сценарию. Для парка сохранены 15 исходных кадров, для встречи сразу открывается диалог.

## Как добавить ещё одну сцену

Поместите ролик в assets/video. Для преобразования исходника из корня проекта используйте FFmpeg.

~~~powershell
ffmpeg -i intro.mp4 -vf "scale=960:-2,fps=24" -c:v libvpx -b:v 1800k -c:a libvorbis assets/video/intro.webm
ffprobe -v error -show_entries format=duration assets/video/intro.webm
~~~

В существующий объект сцены после id вставьте две строки. Укажите фактическую длительность в секундах. При слишком маленьком значении конец обрежется, при слишком большом возможна задержка.

~~~json
"video": "video/intro.webm",
"videoSeconds": 15,
~~~

Запустите .\gradlew.bat :lwjgl3:run. При первой сборке нужен доступ к Maven Central. Для Android используйте .\gradlew.bat -Pandroid=true :android:assembleDebug.

## Как работает автономный запуск

play.bat использует preview/game.jar и библиотеки preview/lib. В этой сборке вместо декодера из core скомпилирован preview/src/Movie.java. Он читает JPEG из ZIP по времени игры, 24 кадра в секунду, и отдельно запускает Vorbis. Если установлена Android Studio, скрипт выбирает её Java. Иначе использует JAVA_HOME или java из PATH.

Для нового ролика в автономной версии дополнительно подготовьте оба файла. Для каждого ролика используйте новую пустую папку кадров. Команды рассчитаны на видео со звуком и установленный JDK.

~~~powershell
New-Item -ItemType Directory build/intro-frames
ffmpeg -i assets/video/intro.webm -vf "fps=24,scale=768:432" -q:v 5 -start_number 0 "build/intro-frames/%03d.jpg"
jar cfM0 preview/movies/intro.zip -C build/intro-frames .
ffmpeg -i assets/video/intro.webm -vn -c:a copy preview/movies/intro.ogg
~~~

После изменений Java автономный JAR нужно пересобрать. В PowerShell из корня проекта выполните

~~~powershell
$src = (Get-ChildItem core/src,lwjgl3/src -Recurse -Filter *.java | Where-Object Name -ne Movie.java).FullName
javac --release 8 -encoding UTF-8 -cp "preview/lib/*" -d build/offline $src preview/src/Movie.java
if ($LASTEXITCODE -eq 0) { jar cf preview/game.jar -C build/offline . }
.\play.bat --verify-story
~~~

Проверка сюжета проверяет связи 23 сцен. Для проверки воспроизведения отдельно запустите игру, дождитесь первого выбора и повторите с пропуском. Автономный тест прошёл с включённым аудиодвижком. Проверка Gradle с настоящим декодером и запуск на Android остались открытыми из-за недоступности Maven Central.
