package com.dboat.dboataiagent.agent;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

//EqualsAndHashCode 用于生成 hash、equals方法
//callSuper = true 若不设callSuper=true，生成的方法会忽略父类传承的 字段
//@Data 注解包含 @EqualsAndHashCode（默认 callSuper = false），若继承场景使用 @Data，需额外补充 @EqualsAndHashCode(callSuper = true) 覆盖默认配置。
@Data
@EqualsAndHashCode(callSuper = true)
@Slf4j
public abstract class ReactAgent extends BaseAgent{

	/**
	 * 思考 是否要行动
	 * @return
	 */
	public abstract boolean think();

	/**
	 * 行动
	 * @return
	 */
	public abstract String act();

	/**
	 * 本agent的步骤：先思考，再行动
	 * 实现类  只要定义  think()、act() 定义好 特定ai的 思考方法让ai做决策是否持续跑  act() 行为
	 * @return
	 */
	@Override
	public String step() {
		try {
			boolean isAct = think();
			if (!isAct){
				return "think is over,no action needed";
			}
			return this.act();
		} catch (Exception e) {
			log.error("agent step error: {}",e.getMessage(),e);
			return "步骤失败：" + e.getMessage();
		}
	}
}
