package com.example.springai.config;

import com.example.springai.embedding.KnowledgeBaseService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时把内置知识文本写入向量库。
 *
 * 实现 ApplicationRunner 接口，应用启动完成、Bean 就绪后，run() 会自动执行一次，
 * 保证 RAG 接口有知识可用。SimpleVectorStore 存在内存中，每次重启都需要重新灌入。
 */
@Component
public class KnowledgeDataInitializer implements ApplicationRunner {

    /** 内置的知识语料：以字符串块的形式直接写在代码里，仅供演示。 */
    private static final List<String> KNOWLEDGE = List.of(
            """
            《平凡的世界》是路遥创作的长篇小说，全景式展现中国当代城乡社会生活。小说以孙少安、孙少平兄弟为中心，刻画了普通人在大时代历史进程中所走过的艰难曲折的道路，歌颂了劳动人民自强不息、艰苦奋斗的精神，被誉为"茅盾文学奖皇冠上的明珠"。
            """,
            """
            《平凡的世界》以1975至1985年十年为背景，通过双水村孙家两兄弟的命运，写尽黄土高原上普通人的悲欢与挣扎。孙少安扎根土地，在改革浪潮中艰难创业；孙少平怀揣理想，在苦难中磨砺灵魂。路遥以质朴笔触告诉我们：平凡的人，也能活出不平凡的人生。
            """,
            """
            鲁迅，原名周树人，中国现代文学的奠基人。他以笔为枪，横眉冷对千夫指，俯首甘为孺子牛。《呐喊》《彷徨》揭开旧社会的伤疤，《狂人日记》发出"救救孩子"的呐喊。他是清醒的批判者，更是孤独的斗士，用匕首般犀利的文字，唤醒沉睡的国民灵魂。
            """,
            """
            迈克尔·杰克逊，流行音乐之王，20世纪最具影响力的艺术家之一。他的《Thriller》专辑销量破亿，至今无人超越；太空步、机械舞风靡全球，重新定义了音乐录影带。从童星到天王，他用歌声传递爱与和平，也承受着世人的误解。舞台之上，他永远是那个最闪耀的传奇。
            """,
            """
            《三体》是刘慈欣创作的科幻长篇小说，讲述了地球文明与三体文明之间的信息交流、生死搏杀及两个文明在宇宙中的兴衰历程。作品以宏大叙事和硬核科学设定著称，刘慈欣因此成为中国首位雨果奖最佳长篇小说奖得主。
            """,
            """
            《百年孤独》是哥伦比亚作家加西亚·马尔克斯的代表作，也是魔幻现实主义文学经典。小说以布恩迪亚家族七代人的传奇故事为线索，描写了马孔多小镇百年的兴衰，深刻反映了拉丁美洲的历史与社会现实，马尔克斯因此获得诺贝尔文学奖。
            """,
            """
            《老人与海》是海明威的巅峰之作，讲述老渔夫圣地亚哥在海上与一条大马林鱼搏斗的故事。他以"人可以被毁灭，但不能被打败"的精神，展现了人类在逆境中不屈的意志。该作使海明威获得普利策奖和诺贝尔文学奖。
            """,
            """
            《西游记》是明代吴承恩创作的神魔小说，中国古典四大名著之一。故事讲述唐僧师徒四人西天取经，历经九九八十一难。孙悟空神通广大、嫉恶如仇，猪八戒贪吃好色却忠诚，沙僧任劳任怨，是影响最为深远的中国古典小说之一。
            """
    );

    private final KnowledgeBaseService knowledgeBaseService;

    public KnowledgeDataInitializer(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    /** 应用启动后，把每一条知识文本写入向量库。 */
    @Override
    public void run(ApplicationArguments args) {
        KNOWLEDGE.forEach(knowledgeBaseService::addKnowledge);
    }
}
