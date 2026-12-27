<#
.SYNOPSIS
    初始化 FRAME 的 gameatlas 数据库：创建表结构，再导入 24 部游戏的种子数据。

.DESCRIPTION
    默认使用 application.properties 中的同一组开发库配置：
      jdbc:mysql://192.168.31.129:3306/gameatlas，用户 root，密码 root
    也可以通过环境变量 DB_URL / DB_USERNAME / DB_PASSWORD 覆盖。
    脚本会读取 database/schema.sql（幂等建库建表）和 database/seed.sql（幂等更新种子数据）。

.EXAMPLE
    powershell -ExecutionPolicy Bypass -File .\scripts\init-database.ps1

.EXAMPLE
    $env:DB_URL = 'jdbc:mysql://localhost:3306/gameatlas'
    $env:DB_USERNAME = 'root'
    $env:DB_PASSWORD = 'your-password'
    .\scripts\init-database.ps1

.EXAMPLE
    # 已有数据库只补本轮新增的用户、评分、评论表，不重跑种子数据
    .\scripts\init-database.ps1 -SchemaOnly
#>
param(
    [string]$MysqlExe = '',
    [switch]$SchemaOnly
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$dbHost = '192.168.31.129'
$dbPort = 3306
$dbUser = 'root'
$dbPassword = 'root'

if ($env:DB_URL -and ($env:DB_URL -match '^jdbc:mysql://([^/:?]+)(?::(\d+))?/')) {
    $dbHost = $Matches[1]
    if ($Matches[2]) { $dbPort = [int]$Matches[2] }
}
if ($env:DB_USERNAME) { $dbUser = $env:DB_USERNAME }
if ($env:DB_PASSWORD) { $dbPassword = $env:DB_PASSWORD }

if (-not $MysqlExe) {
    $candidates = @(
        'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe',
        'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe',
        'C:\Program Files\MySQL\MySQL Server 9.0\bin\mysql.exe'
    )
    $MysqlExe = $candidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
    if (-not $MysqlExe) {
        $mysqlCommand = Get-Command mysql.exe -ErrorAction SilentlyContinue
        if ($mysqlCommand) { $MysqlExe = $mysqlCommand.Source }
    }
}
if (-not $MysqlExe -or -not (Test-Path -LiteralPath $MysqlExe)) {
    throw '找不到 mysql.exe。请安装 MySQL 命令行客户端，或用 -MysqlExe 指定完整路径。'
}

$mysqlArgs = @(
    '-h', $dbHost, '-P', [string]$dbPort, '-u', $dbUser,
    '--default-character-set=utf8mb4', '--connect-timeout=10'
)

# 用 MYSQL_PWD 传递密码，避免命令行警告，也避免密码出现在进程参数里。
$previousMysqlPwd = $env:MYSQL_PWD
$env:MYSQL_PWD = $dbPassword
try {
    Write-Host "→ 连接 MySQL $dbHost`:$dbPort（用户：$dbUser）"
    $schemaPath = Join-Path $projectRoot 'database\schema.sql'
    $seedPath = Join-Path $projectRoot 'database\seed.sql'

    # 关键：让 mysql.exe 直接从 UTF-8 文件读取 stdin，而不是把 .NET 字符串管道传给它。
    # Windows PowerShell 5.1 默认用 ASCII 编码管道输入，中文会变成 “?”；重定向文件没有这个问题。
    $schemaProcess = Start-Process -FilePath $MysqlExe -ArgumentList $mysqlArgs `
        -RedirectStandardInput $schemaPath -NoNewWindow -Wait -PassThru
    if ($schemaProcess.ExitCode -ne 0) { throw "建表脚本执行失败（退出码 $($schemaProcess.ExitCode)）" }

    if ($SchemaOnly) {
        Write-Host '✓ 表结构已更新（已跳过种子数据）。'
    } else {
        $seedProcess = Start-Process -FilePath $MysqlExe -ArgumentList $mysqlArgs `
            -RedirectStandardInput $seedPath -NoNewWindow -Wait -PassThru
        if ($seedProcess.ExitCode -ne 0) { throw "种子数据导入失败（退出码 $($seedProcess.ExitCode)）" }

        Write-Host '✓ gameatlas 数据库已初始化 / 更新。'
    }
    Write-Host '  接着运行：mvn spring-boot:run，然后打开 http://localhost:8080'
}
finally {
    if ($null -eq $previousMysqlPwd) {
        Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
    } else {
        $env:MYSQL_PWD = $previousMysqlPwd
    }
}
