# Command: /ddd-model

> 触发 DDD 事件风暴建模流程。用户提供业务需求后，AI 按照严格的 6 阶段流程进行领域建模。

## 使用方式

### 方式 1：在对话中直接使用
将以下 prompt 发送给 AI（替换 `{{需求描述}}` 为实际需求）：

```
请按照 skills/ddd/ddd-modeling-workflow.md 中定义的建模流程，对以下需求进行 DDD 领域建模：

{{需求描述}}

要求：
1. 严格按照 6 个阶段顺序执行，不可跳步
2. 每个阶段必须显式输出结果
3. 每个阶段的检查点必须全部通过才能进入下一阶段
4. 遇到不确定的业务逻辑，列入待确认问题并向我提问
```

### 方式 2：通过 task 委托给 subagent
在 Sisyphus/OpenCode 环境中，可以这样委托：

```typescript
task(
  category="ultrabrain",
  load_skills=["ddd-modeling-workflow", "ddd-event-storming", "ddd-aggregate", "ddd-domain-event", "ddd-domain-command"],
  run_in_background=false,
  description="DDD 领域建模",
  prompt=`
    TASK: 对以下业务需求执行 DDD 事件风暴建模流程
    
    EXPECTED OUTCOME: 
    - 完整的领域事件清单（含字段）
    - 完整的领域命令清单（含参数）
    - Policy 清单
    - 聚合设计（含聚合根、ID、状态数据、业务规则）
    - 聚合间关系
    - 待确认问题清单
    
    MUST DO:
    - 严格按照 ddd-modeling-workflow.md 中的 6 个阶段顺序执行
    - 每个阶段必须显式输出结果表格
    - 每个阶段检查点必须全部通过
    - 事件用完成时态命名
    - 命令用祈使句命名
    - 聚合由功能定义，不是数据库表
    
    MUST NOT DO:
    - 不可跳过任何阶段
    - 不可从数据库表结构出发思考
    - 不可设计贫血模型
    - 不可忽略检查点
    
    CONTEXT:
    业务需求：
    ${用户的需求描述}
  `
)
```

### 方式 3：在 AGENTS.md 中注册为项目命令
在项目的 AGENTS.md 中添加：

```markdown
## 自定义命令

### /ddd-model
触发 DDD 事件风暴建模流程。
- 加载 skills: ddd-modeling-workflow, ddd-event-storming, ddd-aggregate, ddd-domain-event, ddd-domain-command
- 执行 skills/ddd/ddd-modeling-workflow.md 中定义的 6 阶段流程
- 用户参数作为业务需求输入
```

---

## Skill 加载建议

根据建模深度，选择加载不同的 skill 组合：

| 场景 | 加载的 skills |
|------|-------------|
| 快速建模（只要事件+命令+聚合） | `ddd-modeling-workflow` |
| 标准建模（含架构决策） | `ddd-modeling-workflow`, `ddd-event-storming`, `ddd-aggregate`, `ddd-domain-event`, `ddd-domain-command` |
| 完整建模（含实现指导） | 上面全部 + `ddd-ports-adapters`, `ddd-cqrs`, `ddd-persistence`, `ddd-domain-service` |

---

## 示例

用户输入：
```
/ddd-model 电商平台的订单模块：用户可以浏览商品、加入购物车、下单、支付、取消订单。商家可以发货、用户可以确认收货和申请退款。
```

AI 将按照 6 阶段流程输出：
1. 领域事件清单（已创建订单、已支付订单、已取消订单、已发货、已确认收货、已申请退款...）
2. 领域命令清单（创建订单、支付订单、取消订单、发货、确认收货、申请退款...）
3. Policy 清单（支付成功后通知商家、发货后通知用户...）
4. 聚合设计（订单聚合、购物车聚合、退款聚合...）
5. 完备性验证
6. 最终建模结果
