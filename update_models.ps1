$files = Get-ChildItem -Path "C:\Users\owen\Desktop\BeTheCoach\src\main\java\com\owen\bethecoach\models" -Filter "*.java"

foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw
    $content = $content -replace "import javax.persistence\.\*;", "import jakarta.persistence.*;"
    Set-Content $file.FullName $content
}
