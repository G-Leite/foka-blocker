package app.foka.model.foka.system;

import java.io.IOException;

public final class Inicializacao {
    private Inicializacao() {}

    public static boolean ativa() throws IOException {
        return Comandos.powershell("Get-ScheduledTask -TaskName Foka -ErrorAction Stop") == 0;
    }

    public static void ativar() throws IOException {
        String exe = System.getProperty("jpackage.app-path"); // só existe no app instalado
        if (exe == null) throw new IOException("Disponível apenas na versão instalada.");

        executar("$u=[Security.Principal.WindowsIdentity]::GetCurrent().Name;"
                + "$a=New-ScheduledTaskAction -Execute " + Comandos.aspas(exe) + ";"
                + "$t=New-ScheduledTaskTrigger -AtLogOn -User $u;"
                + "$p=New-ScheduledTaskPrincipal -UserId $u -LogonType Interactive -RunLevel Highest;"
                + "$s=New-ScheduledTaskSettingsSet -AllowStartIfOnBatteries "
                + "-DontStopIfGoingOnBatteries -ExecutionTimeLimit ([TimeSpan]::Zero);"
                + "Register-ScheduledTask -TaskName Foka -Action $a -Trigger $t "
                + "-Principal $p -Settings $s -Force");
    }

    public static void desativar() throws IOException {
        executar("Unregister-ScheduledTask -TaskName Foka -Confirm:$false");
    }

    private static void executar(String script) throws IOException {
        if (Comandos.powershell("$ErrorActionPreference='Stop';" + script) != 0) {
            throw new IOException("O Windows recusou a alteração.");
        }
    }
}