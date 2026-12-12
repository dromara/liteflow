package com.yomahub.liteflow.test.sql;

import com.yomahub.liteflow.parser.constant.ReadType;
import com.yomahub.liteflow.parser.sql.polling.impl.ChainReadPollTask;
import com.yomahub.liteflow.parser.sql.read.SqlRead;
import com.yomahub.liteflow.parser.sql.read.vo.ChainVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

class ChainReadPollTaskTest {

	@Test
	@SuppressWarnings("unchecked")
	void firstPollOnlySavesChangedChains() {
		ChainVO plain = new ChainVO();
		plain.setChainId("plain");
		plain.setBody("THEN(a,b);");
		ChainVO routed = new ChainVO();
		routed.setChainId("routed");
		routed.setBody("THEN(b,c);");
		routed.setRoute("a");
		List<ChainVO> chains = Arrays.asList(plain, routed);
		SqlRead<ChainVO> read = Mockito.mock(SqlRead.class, Mockito.CALLS_REAL_METHODS);
		Mockito.when(read.type()).thenReturn(ReadType.CHAIN);
		Mockito.when(read.read()).thenReturn(chains);
		List<ChainVO> saved = new ArrayList<>();
		ChainReadPollTask task = new ChainReadPollTask(read) {
			@Override
			public void doSave(List<ChainVO> changed) {
				saved.addAll(changed);
			}
		};

		task.initData(chains);
		task.execute();
		Assertions.assertTrue(saved.isEmpty());

		routed.setRoute("b");
		task.execute();
		task.execute();
		Assertions.assertEquals(Collections.singletonList(routed), saved);
	}
}
