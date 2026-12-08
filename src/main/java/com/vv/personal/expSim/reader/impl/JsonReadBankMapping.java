package com.vv.personal.expSim.reader.impl;

import com.vv.personal.expSim.reader.JsonReader;
import com.vv.personal.twm.artifactory.generated.expSim.ExpenseSimProto;

/**
 * @author Vivek
 * @since 2026-12-05
 */
public class JsonReadBankMapping extends JsonReader<ExpenseSimProto.BankMapping.Builder> {

    public JsonReadBankMapping(String jsonLocation) {
        super(jsonLocation);
    }

    @Override
    public ExpenseSimProto.BankMapping.Builder builderRead() {
        ExpenseSimProto.BankMapping.Builder builder = ExpenseSimProto.BankMapping.newBuilder();
        builderRead(builder);
        return builder;
    }

}
