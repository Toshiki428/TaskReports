# TaskReports

日々の作業報告を管理するためのシンプルなAndroidアプリケーションです。

## 概要

このアプリケーションは、日々のタスクや作業内容を「レポート」として記録し、管理することを目的としています。

シンプルな操作で、レポートの作成、確認、編集、削除が可能です。

## スクリーンショット

![イメージ](./docs/task-reports.png)

## 主な機能

- レポートの作成・編集・削除
- レポートの一覧表示
- レポートの詳細表示
- （カテゴリによる分類機能など）

## 使用技術

- 言語: Kotlin
- アーキテクチャ: MVVM (ViewModel, Repository)
- UI: Android UI (XML, View Binding)
- 状態管理: [StateFlow](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow) - ViewModelからUIへのリアクティブなデータ通知に使用
- 非同期処理: Coroutines
- データ永続化: Room
- DI (依存性注入): （ViewModelFactoryによる手動DI）

## ビルド方法

Android Studioでこのプロジェクトを開き、ビルドしてください。特別な設定は不要です。
