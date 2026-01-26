package com.smart.common.utils;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.metamodel.SingularAttribute;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.lang.Nullable;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Specification shortcut.
 *
 * <p>E: Entity; F: Field;
 *
 * <ul>
 *   <li>eq : Equal
 *   <li>neq : Not equal
 *   <li>ge : Greater than
 *   <li>le : Less than
 *   <li>geq : Greater than or equal to
 *   <li>leq : Less than or equal to
 * </ul>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SpecificationUtil {

  private static final int MAX_ELEMENT = 999;

  public static <T> Collection<List<T>> split(Collection<T> textIds, int chunkSize) {
    final AtomicInteger counter = new AtomicInteger();
    return textIds.stream()
        .collect(Collectors.groupingBy(it -> counter.getAndIncrement() / chunkSize))
        .values();
  }

  public static <T, K> Specification<T> inHugeCollection(
      Function<Collection<K>, Specification<T>> funcApplyWithCollection, Collection<K> ids) {
    if (CollectionUtils.isEmpty(ids)) {
      return nothing();
    }
    final Collection<List<K>> idsCollection = split(ids, MAX_ELEMENT);
    Specification<T> specification = (root, criteria, builder) -> builder.disjunction();
    for (final List<K> id : idsCollection) {
      specification = specification.or(funcApplyWithCollection.apply(id));
    }
    return specification;
  }

  public static <T> Specification<T> nothing() {
    return (root, query, builder) -> null;
  }

  public static <E> Specification<E> always() {
    return (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
  }

  public static <E> Specification<E> never() {
    return (root, query, criteriaBuilder) -> criteriaBuilder.disjunction();
  }

  @SafeVarargs
  public static <E> Specification<E> and(Specification<E> first, Specification<E>... others) {
    var otherSpecs = toCollection(others);

    if (otherSpecs.isEmpty()) {
      return first;
    }

    var result = first;

    for (var spec : otherSpecs) {
      result = result.and(spec);
    }

    return result;
  }

  @SafeVarargs
  public static <E> Specification<E> or(Specification<E> first, Specification<E>... others) {
    var otherSpecs = toCollection(others);

    if (otherSpecs.isEmpty()) {
      return first;
    }

    var result = first;

    for (var spec : otherSpecs) {
      result = result.or(spec);
    }

    return result;
  }

  @SafeVarargs
  public static <E> Collection<E> findAll(
      JpaSpecificationExecutor<E> executor,
      Specification<E> firstSpec,
      Specification<E>... otherSpecs) {
    return executor.findAll(and(firstSpec, otherSpecs));
  }

  @SafeVarargs
  public static <E> Optional<E> findOne(
      JpaSpecificationExecutor<E> executor,
      Specification<E> firstSpec,
      Specification<E>... otherSpecs) {
    return executor.findOne(and(firstSpec, otherSpecs));
  }

  @SafeVarargs
  public static <E> Optional<E> safeFindOne(
      JpaSpecificationExecutor<E> executor,
      Specification<E> firstSpec,
      Specification<E>... otherSpecs) {
    return findAll(executor, and(firstSpec, otherSpecs)).stream().findFirst();
  }

  public static <E, F> Specification<E> eq(String attribute, F value) {
    return Objects.isNull(value)
        ? always()
        : (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get(attribute), value);
  }

  public static <E, F> Specification<E> eq(SingularAttribute<? super E, F> attribute, F value) {
    return Objects.isNull(value)
        ? nothing()
        : (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get(attribute), value);
  }

  public static <E, F> Specification<E> neq(String attribute, F value) {
    return Objects.isNull(value)
        ? always()
        : (root, query, criteriaBuilder) -> criteriaBuilder.notEqual(root.get(attribute), value);
  }

  public static <E, F> Specification<E> neq(SingularAttribute<? super E, F> attribute, F value) {
    return Objects.isNull(value)
        ? nothing()
        : (root, query, criteriaBuilder) -> criteriaBuilder.notEqual(root.get(attribute), value);
  }

  public static <E, F extends Comparable<? super F>> Specification<E> ge(
      String attribute, F value) {
    return Objects.isNull(value)
        ? always()
        : (root, query, criteriaBuilder) -> criteriaBuilder.greaterThan(root.get(attribute), value);
  }

  public static <E, F extends Comparable<? super F>> Specification<E> ge(
      SingularAttribute<? super E, F> attribute, F value) {
    return Objects.isNull(value)
        ? nothing()
        : (root, query, criteriaBuilder) -> criteriaBuilder.greaterThan(root.get(attribute), value);
  }

  public static <E, F extends Comparable<? super F>> Specification<E> le(
      String attribute, F value) {
    return Objects.isNull(value)
        ? always()
        : (root, query, criteriaBuilder) -> criteriaBuilder.lessThan(root.get(attribute), value);
  }

  public static <E, F extends Comparable<? super F>> Specification<E> le(
      SingularAttribute<? super E, F> attribute, F value) {
    return Objects.isNull(value)
        ? nothing()
        : (root, query, criteriaBuilder) -> criteriaBuilder.lessThan(root.get(attribute), value);
  }

  public static <E, F extends Comparable<? super F>> Specification<E> geq(
      String attribute, F value) {
    return Objects.isNull(value)
        ? always()
        : (root, query, criteriaBuilder) ->
            criteriaBuilder.greaterThanOrEqualTo(root.get(attribute), value);
  }

  public static <E, F extends Comparable<? super F>> Specification<E> geq(
      SingularAttribute<? super E, F> attribute, F value) {
    return Objects.isNull(value)
        ? nothing()
        : (root, query, criteriaBuilder) ->
            criteriaBuilder.greaterThanOrEqualTo(root.get(attribute), value);
  }

  public static <E, F extends Comparable<? super F>> Specification<E> leq(
      String attribute, F value) {
    return Objects.isNull(value)
        ? always()
        : (root, query, criteriaBuilder) ->
            criteriaBuilder.lessThanOrEqualTo(root.get(attribute), value);
  }

  public static <E, F extends Comparable<? super F>> Specification<E> leq(
      SingularAttribute<? super E, F> attribute, F value) {
    return Objects.isNull(value)
        ? nothing()
        : (root, query, criteriaBuilder) ->
            criteriaBuilder.lessThanOrEqualTo(root.get(attribute), value);
  }

  public static <E> Specification<E> like(String attribute, String value) {
    return StringUtils.isBlank(value)
        ? nothing()
        : (root, query, criteriaBuilder) ->
            likePredicate(criteriaBuilder, root.get(attribute), value);
  }

  @SuppressWarnings("unchecked")
  public static <E, F> Specification<E> like(
      SingularAttribute<? super E, F> attribute, String value) {
    if (StringUtils.isBlank(value)) {
      return nothing();
    }

    if (String.class.isAssignableFrom(attribute.getJavaType())) {
      return (root, query, criteriaBuilder) ->
          likePredicate(
              criteriaBuilder, root.get((SingularAttribute<? super E, String>) attribute), value);
    }

    return (root, query, criteriaBuilder) ->
        likePredicate(criteriaBuilder, root.get(attribute).as(String.class), value);
  }

  public static <E> Specification<E> in(String attribute, Collection<?> values) {
    return CollectionUtils.isEmpty(values)
        ? always()
        : (root, query, criteriaBuilder) -> root.get(attribute).in(values);
  }

  public static <E, F> Specification<E> in(
      SingularAttribute<? super E, F> attribute, Collection<? extends F> values) {
    return CollectionUtils.isEmpty(values)
        ? nothing()
        : (root, query, criteriaBuilder) -> root.get(attribute).in(values);
  }

  @SafeVarargs
  public static <E, F> Specification<E> in(String attribute, F... values) {
    return in(attribute, toCollection(values));
  }

  @SafeVarargs
  public static <E, F> Specification<E> in(SingularAttribute<? super E, F> attribute, F... values) {
    return in(attribute, toCollection(values));
  }

  public static <E> Specification<E> notIn(String attribute, Collection<?> values) {
    return Specification.not(in(attribute, values));
  }

  public static <E, F> Specification<E> notIn(
      SingularAttribute<? super E, F> attribute, Collection<? extends F> values) {
    return Specification.not(in(attribute, values));
  }

  public static <E, F extends Comparable<? super F>> Specification<E> between(
      String attribute, F fromValue, F toValue) {
    if (Objects.isNull(fromValue) && Objects.isNull(toValue)) {
      return nothing();
    }

    throwIfInvalidRange(fromValue, toValue);

    return (root, query, criteriaBuilder) ->
        criteriaBuilder.between(root.get(attribute), fromValue, toValue);
  }

  public static <E, F extends Comparable<? super F>> Specification<E> between(
      SingularAttribute<? super E, F> attribute, F fromValue, F toValue) {
    if (Objects.isNull(fromValue) && Objects.isNull(toValue)) {
      return nothing();
    }

    throwIfInvalidRange(fromValue, toValue);

    return (root, query, criteriaBuilder) ->
        criteriaBuilder.between(root.get(attribute), fromValue, toValue);
  }

  public static <E, F extends Comparable<? super F>> Specification<E> notBetween(
      String attribute, F fromValue, F toValue) {
    return Specification.not(between(attribute, fromValue, toValue));
  }

  public static <E, F extends Comparable<? super F>> Specification<E> notBetween(
      SingularAttribute<? super E, F> attribute, F fromValue, F toValue) {
    return Specification.not(between(attribute, fromValue, toValue));
  }

  public static <E> Specification<E> isNull(String attribute) {
    return (root, query, criteriaBuilder) -> criteriaBuilder.isNull(root.get(attribute));
  }

  public static <E> Specification<E> isNull(SingularAttribute<E, ?> attribute) {
    return (root, query, criteriaBuilder) -> criteriaBuilder.isNull(root.get(attribute));
  }

  public static <E> Specification<E> nonNull(String attribute) {
    return (root, query, criteriaBuilder) -> criteriaBuilder.isNotNull(root.get(attribute));
  }

  public static <E> Specification<E> nonNull(SingularAttribute<E, ?> attribute) {
    return (root, query, criteriaBuilder) -> criteriaBuilder.isNotNull(root.get(attribute));
  }

  private static Predicate likePredicate(
      CriteriaBuilder criteriaBuilder, Expression<String> expression, String value) {
    return criteriaBuilder.like(criteriaBuilder.lower(expression), toPatternValue(value), '\\');
  }

  public static String toPatternValue(String value) {
    var valueLowerCase = StringUtils.lowerCase(value);

    return '%' + valueLowerCase + '%';
  }

  @Nullable
  public static String toNullablePatternValue(@Nullable String value) {
    if (StringUtils.isBlank(value)) {
      return null;
    }

    return toPatternValue(value);
  }

  private static <E> Collection<E> toCollection(E[] values) {
    if (ArrayUtils.isEmpty(values)) {
      return Collections.emptyList();
    }

    return new HashSet<>(Arrays.asList(values));
  }

  private static <F extends Comparable<? super F>> void throwIfInvalidRange(
      F fromValue, F toValue) {
    /*if (LogicUtils.isNaturalDecreasing(fromValue, toValue)) {
        throw new CommonException(
                "200",
                String.format("fromValue [%s] cannot be greater than toValue [%s].", fromValue, toValue));
    }*/
  }
}
