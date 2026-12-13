# online-oj 在线判题系统

`online-oj` 位于 `bite-code` 仓库的 `project/online-oj` 目录下，是仓库内的一个子项目，不是独立仓库。

## 只检出本项目（稀疏检出）

仓库是学习合集，`online-oj` 只是其中一个子目录。只想拿到这个项目时，用稀疏检出（sparse-checkout）只拉取 `project/online-oj`，不下载其他目录。

全新克隆，只检出本项目：

```bash
git clone --sparse git@gitee.com:wunameor/bite-code.git
cd bite-code
git sparse-checkout set project/online-oj
```

GitHub 镜像：

```bash
git clone --sparse git@github.com:wunameor/bite-code.git
cd bite-code
git sparse-checkout set project/online-oj
```

已经有完整克隆时，切换为只保留本项目：

```bash
git sparse-checkout set project/online-oj
```

需要重新看到仓库的全部目录时：

```bash
git sparse-checkout disable
```

查看当前稀疏检出范围：

```bash
git sparse-checkout list
```

## 在 IDEA 中导入

只导入本项目，不要打开 `bite-code` 根目录（会把其他学习目录一起索引进来）：

```text
File -> Open -> 选择 project/online-oj/pom.xml -> Open as Project
```
