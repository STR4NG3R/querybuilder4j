package io.github.str4ng3r.common;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;

/**
 * The one-parameter and no-parameter overloads of where/andWhere/having/andHaving must build
 * exactly the same SQL and parameters as the lambda form.
 */
public class WhereShortcutsTest {

    private static void same(QueryBuilder<?> lambda, QueryBuilder<?> shortcut) throws Exception {
        SqlParameter a = lambda.getSqlAndParameters();
        SqlParameter b = shortcut.getSqlAndParameters();
        assertEquals(a.getSql(), b.getSql());
        assertEquals(a.getListParameters(), b.getListParameters());
    }

    @Test
    public void whereWithOneParameter() throws Exception {
        same(new Selector().select("users", "id").where("id = :id", p -> p.put("id", 1)),
             new Selector().select("users", "id").where("id = :id", "id", 1));
        assertEquals(Arrays.<Object>asList(1),
                new Selector().select("users", "id").where("id = :id", "id", 1).getSqlAndParameters().getListParameters());
    }

    @Test
    public void whereWithoutParameters() throws Exception {
        SqlParameter q = new Selector().select("users", "id").where("deletedAt IS NULL").getSqlAndParameters();
        assertEquals("SELECT id FROM users WHERE deletedAt IS NULL", q.getSql().trim());
        assertEquals(0, q.getListParameters().size());
    }

    @Test
    public void andWhereChainsTheShortcuts() throws Exception {
        same(new Selector().select("users", "id")
                        .where("role = :role", p -> p.put("role", "admin"))
                        .andWhere("active = :active", p -> p.put("active", true))
                        .andWhere("deletedAt IS NULL", null),
             new Selector().select("users", "id")
                        .where("role = :role", "role", "admin")
                        .andWhere("active = :active", "active", true)
                        .andWhere("deletedAt IS NULL"));
    }

    @Test
    public void aCollectionStillExpandsToOnePlaceholderPerElement() throws Exception {
        SqlParameter q = new Selector().select("users", "id")
                .where("id IN (:ids)", "ids", Arrays.asList(1, 2, 3)).getSqlAndParameters();
        assertEquals("SELECT id FROM users WHERE id IN (?,?,?)", q.getSql().trim());
        assertEquals(Arrays.<Object>asList(1, 2, 3), q.getListParameters());
    }

    @Test
    public void whereReplacesThePreviousCriteriaLikeTheLambdaForm() throws Exception {
        same(new Selector().select("users", "id").where("a = :a", p -> p.put("a", 1)).where("b = :b", p -> p.put("b", 2)),
             new Selector().select("users", "id").where("a = :a", "a", 1).where("b = :b", "b", 2));
    }

    @Test
    public void nullValueIsBound() throws Exception {
        assertEquals(Arrays.asList((Object) null),
                new Selector().select("users", "id").where("name = :n", "n", null).getSqlAndParameters().getListParameters());
    }

    @Test
    public void havingShortcuts() throws Exception {
        same(new Selector().select("orders", "userId", "COUNT(*) c").groupBy("userId")
                        .having("COUNT(*) > :min", p -> p.put("min", 2)).andHaving("SUM(total) > 0", null),
             new Selector().select("orders", "userId", "COUNT(*) c").groupBy("userId")
                        .having("COUNT(*) > :min", "min", 2).andHaving("SUM(total) > 0"));
        same(new Selector().select("orders", "userId").groupBy("userId").having("COUNT(*) > 1", null)
                        .andHaving("MAX(total) < :max", p -> p.put("max", 10)),
             new Selector().select("orders", "userId").groupBy("userId").having("COUNT(*) > 1")
                        .andHaving("MAX(total) < :max", "max", 10));
    }

    @Test
    public void updateAndDeleteGetThemToo() throws Exception {
        same(new Update().from("users").setColumnsValuesToUpdate(v -> v.put("name", "x"))
                        .where("id = :id", p -> p.put("id", 7)),
             new Update().from("users").setColumnsValuesToUpdate(v -> v.put("name", "x"))
                        .where("id = :id", "id", 7));
        same(new Delete().from("users").where("id = :id", p -> p.put("id", 7)).andWhere("role = :r", p -> p.put("r", "x")),
             new Delete().from("users").where("id = :id", "id", 7).andWhere("role = :r", "r", "x"));
    }
}
