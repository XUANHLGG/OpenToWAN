
<p align="center">
  <img src="icon.png" alt="OpenToWAN 图标">
</p>

OpenToWAN 是一个专为 Minecraft 26.2-snapshot-7 设计的轻量 Fabric 客户端 Mod。它把原版“多人游戏”改得更接近一个简易独立服。

它仍然使用 Mojang 官方好友、正版登录和在线加入流程，只是补了一些服主开服时常用的功能。

## 功能

- 可配置内置服务器最大人数。
- 自动同意收到的好友请求。
- 自动同意好友加入世界请求。
- 可选房主权限：让房主能管理房间，但不把命令权限发给所有加入玩家。
- 给内置服务器补充类似独立服的 `/ban`、`/banlist`、`/pardon` 管理命令，同时防止封禁房主。
- 配置项集成到原版“多人游戏”界面。

## 配置

OpenToWAN 的配置文件位置：

```
config/opentowan.properties
```

游戏内“多人游戏”界面可以修改：

- `maxPlayers`：最大人数。
- `hostHasOwnerPermissions`：房主权限。
- `autoAcceptFriendRequests`：自动同意好友请求。
- `autoAcceptWorldJoinRequests`：自动同意加入请求。

开启自动同意好友请求后，Mod 每 10 秒主动刷新一次好友请求列表。开启自动同意加入请求后，只要房主收到好友加入请求就会立即同意。

## 许可证

MIT
