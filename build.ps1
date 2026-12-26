$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$lib = 'libs/heroes_task_lib-1.0-SNAPSHOT.jar'
$jdk = ''
if ($env:JAVA_HOME) {
    $jdk = $env:JAVA_HOME.TrimEnd('\', '/')
    if ((Split-Path -Leaf $jdk) -ne 'bin') {
        $jdk = Join-Path $jdk 'bin'
    }
}

function Invoke-JdkTool($tool, $options) {
    $exe = if ($jdk) { Join-Path $jdk "$tool.exe" } else { $tool }
    & $exe @options
    if ($LASTEXITCODE -ne 0) { throw "$tool failed" }
}

$classes = "out/build-$([guid]::NewGuid())"
$files = (Get-ChildItem src/programs/*.java).FullName
Invoke-JdkTool javac (@('--release','17','-encoding','UTF-8','-cp',$lib,'-d',$classes) + $files)
Invoke-JdkTool jar @('cf','heroes_student_task.jar','-C',$classes,'.')
$cp = "heroes_student_task.jar;$lib;out/tests"
Invoke-JdkTool javac @('--release','17','-encoding','UTF-8','-cp',$cp,'-d','out/tests','tests/Checks.java')
Invoke-JdkTool java @('-ea','-cp',$cp,'Checks')
