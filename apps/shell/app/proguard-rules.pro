# Shell ProGuard rules

# Shizuku UserService — class name must stay stable for bindUserService.
-keep class com.metro.shell.statusbar.shizuku.PrivilegedShellService { *; }
-keep class com.metro.shell.statusbar.shizuku.IPrivilegedShell { *; }
-keep class com.metro.shell.statusbar.shizuku.IPrivilegedShell$Stub { *; }
