package com.gitee.qdbp.tools.compare;

/**
 * 文本比对测试
 *
 * @author zhaohuihua
 * @version 20210804
 */
public class TextCompareTest {

    public static void main(String[] args) {
        String source = "开头本期债务。持有人会议机制：本期债务务融资工具的募集说明书的的的在【持有人会议机制】章节中\"test\"设置了对投资者的实体权利映像较大的特别议案，按照本募集说明书约定，特别议案决议生效条件为持有本期债务融资工具表决权超过总表决权数额 90% 的持有人同意。因此，存在特别议案未经投资人同意而生效的情况下，个别投资人虽不同意但已受生效特别议案的约束，自身实体权益存在因服从绝大多数人利益可能受到不利影响的可能的，特别议案如下：";
        String target =                               "本期的债务务融资工具的的的募集说明书的在“持有人会议机制”章节中设置了对投资者实体权利影响较大的\"test\"特别议案，按照本募集说明书约定，特别议案的决议生效条件为持有本期债务融资工具表决权超过总表决权数额【___】的持有人同意。因此，存在特别议案未经全体投资人同意而生效的情况下，个别投资人虽不同意但已受生效特别议案的约束，______等自身实体权益存在因服从绝大多数人利益可能受到不利影响的可能的。";
        String ignore = "_【】[]{}“”,:!?，。：！？ \t\n的吧吗了等";

        DiffInfo diffInfo = CompareTools.textCompare(source, target, true, ignore);
        DiffHtmlOptions options = new DiffHtmlOptions();
        options.setInsertPlaceholder("　");
        options.setInsertTitlePrefix("原文比模板缺少：");
        options.setReplaceTitlePrefix("原文与模板不符，应为：");
        options.setLikeTitlePrefix("不重要的差异：");
        options.setDeleteTitle("这是原文比模板多的部分");

        System.out.println(CompareTools.buildDiffHtml(diffInfo.getDetails(), options));
    }
}
