# JiaoWen Release ProGuard / R8 rules.
# Compose, Room, DataStore, Lifecycle and Coroutines ship their own consumer rules.
# Keep line numbers for readable crash reports without exposing source file names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
