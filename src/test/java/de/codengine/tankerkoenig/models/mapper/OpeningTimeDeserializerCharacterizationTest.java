package de.codengine.tankerkoenig.models.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DateTimeException;
import java.time.DayOfWeek;

import org.junit.Test;

/**
 * Characterization tests: record current behaviour of OpeningTimeDeserializer (via GsonMapper).
 */
public class OpeningTimeDeserializerCharacterizationTest
{
   private static OpeningTime parse(final String text)
   {
      final String json = "{\"text\":\"" + text + "\",\"start\":\"08:00:00\",\"end\":\"20:00:00\"}";
      return GsonMapper.getInstance().fromJson(json, OpeningTime.class);
   }

   @Test
   public void daily()
   {
      final OpeningTime t = parse("täglich");
      assertThat(t.getDays().get()).hasSize(7);
      assertThat(t.includesHolidays()).isTrue();
      assertThat(t.getStart()).isEqualTo("08:00:00");
      assertThat(t.getEnd()).isEqualTo("20:00:00");
      assertThat(t.getText()).isEqualTo("täglich");
   }

   @Test
   public void dailyExceptHoliday()
   {
      final OpeningTime t = parse("täglich ausser Feiertag");
      assertThat(t.getDays().get()).hasSize(7);
      assertThat(t.includesHolidays()).isFalse();
   }

   @Test
   public void dailyExceptSundayAndHoliday()
   {
      final OpeningTime t = parse("täglich ausser Sonn- und Feiertagen");
      assertThat(t.getDays().get()).hasSize(6).doesNotContain(DayOfWeek.SUNDAY);
      assertThat(t.includesHolidays()).isFalse();
   }

   @Test
   public void range()
   {
      final OpeningTime t = parse("Mo-Fr");
      assertThat(t.getDays().get()).containsExactly(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
      assertThat(t.includesHolidays()).isFalse();
   }

   @Test
   public void rangeIntoHoliday()
   {
      final OpeningTime t = parse("Sa-Feiertag");
      assertThat(t.getDays().get()).containsExactly(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
      assertThat(t.includesHolidays()).isTrue();
   }

   @Test
   public void list()
   {
      final OpeningTime t = parse("Mo, Mittwoch,Feiertag");
      assertThat(t.getDays().get()).containsExactly(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);
      assertThat(t.includesHolidays()).isTrue();
   }

   @Test
   public void singleDay()
   {
      final OpeningTime t = parse("Sonntag");
      assertThat(t.getDays().get()).containsExactly(DayOfWeek.SUNDAY);
   }

   @Test
   public void singleHolidayYieldsNoDays()
   {
      final OpeningTime t = parse("Feiertag");
      assertThat(t.getDays().isPresent()).isFalse();
      assertThat(t.includesHolidays()).isTrue();
   }

   @Test
   public void unparsableTextsYieldNoDays()
   {
      for (final String text : new String[] { "foo", "Mo - Fr", "Mo-foo", "Mo,foo", "Mo-So,Feiertag" })
      {
         final OpeningTime t = parse(text);
         assertThat(t.getDays().isPresent()).as(text).isFalse();
         assertThat(t.includesHolidays()).as(text).isFalse();
         assertThat(t.getText()).isEqualTo(text);
      }
   }

   @Test
   public void missingFields()
   {
      final OpeningTime t = GsonMapper.getInstance().fromJson("{}", OpeningTime.class);
      assertThat(t.getText()).isNull();
      assertThat(t.getStart()).isNull();
      assertThat(t.getEnd()).isNull();
      assertThat(t.getDays().isPresent()).isFalse();
      assertThat(t.includesHolidays()).isFalse();
   }

   @Test
   public void emptyText()
   {
      final OpeningTime t = parse("");
      assertThat(t.getDays().isPresent()).isFalse();
      assertThat(t.includesHolidays()).isFalse();
   }

   @Test
   public void dayOfWeekWithHolidayOf()
   {
      assertThat(OpeningTimeDeserializer.DayOfWeekWithHoliday.of(1).getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
      assertThat(OpeningTimeDeserializer.DayOfWeekWithHoliday.of(8)).isEqualTo(
            OpeningTimeDeserializer.DayOfWeekWithHoliday.HOLIDAY);
      assertThat(OpeningTimeDeserializer.DayOfWeekWithHoliday.HOLIDAY.getDayOfWeek()).isNull();
      for (final int bad : new int[] { 0, 9, -1 })
      {
         try
         {
            OpeningTimeDeserializer.DayOfWeekWithHoliday.of(bad);
            throw new AssertionError("expected exception for " + bad);
         }
         catch (final DateTimeException e)
         {
            assertThat(e.getMessage()).isEqualTo("Invalid value for DayOfWeek: " + bad);
         }
      }
   }
}
