package YoutubeArchiverDatabase.model.service;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import YoutubeArchiverDatabase.model.service.search.SearchFilterComparison;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.model.service.search.SearchFilterStringOperation;
import YoutubeArchiverDatabase.model.service.search.SearchFilterTerm;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;

import java.time.Instant;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class YoutubeArchiverQueryBuilder
{
    /// Builds a JPA Criteria Query from a list of "query fields" which will handle simple comparison predicates.
    /// To use the result of this method:  Session.createQuery(...)
    /// @param session Open Database Session
    /// @param entityType Entity type
    /// @param model Search model with which to build the query
    /// @return CriteriaQuery
    /// @param <T> Type of entity
    public static <T extends YoutubeArchiverEntityBase> CriteriaQuery<T> SelectFromWhere(Session session, Class<T> entityType, SearchFilterModel model)
    {
        var builder = session.getCriteriaBuilder();
        var query = builder.createQuery(entityType);

        // Query Root:  Handles type details for the query to be built
        Root<T> root = query.from(entityType);

        // Predicates:  Get added to the query
        var predicates = CreatePredicates(root, builder, model.getSearchTerms());

        // -> session.createQuery(...)
        return query.select(root).where(predicates);
    }

    /// Builds a JPA Criteria Query from a list of "query fields" which will handle simple comparison predicates.
    /// To use the result of this method:  Session.createQuery(...)
    /// @param session Open Database Session
    /// @param entityType Entity type
    /// @param model Search model with which to build the query
    /// @return CriteriaQuery
    /// @param <T> Type of entity
    public static <T extends YoutubeArchiverEntityBase> CriteriaQuery<Long> SelectCountFromWhere(Session session, Class<T> entityType, SearchFilterModel model)
    {
        var builder = session.getCriteriaBuilder();
        var query = builder.createQuery(Long.class);

        // Query Root:  Handles type details for the query to be built
        Root<T> root = query.from(entityType);

        // Predicates:  Get added to the query
        var predicates = CreatePredicates(root, builder, model.getSearchTerms());

        // -> session.createQuery(...)
        return query.select(builder.count()).where(predicates);
    }

    private static <T extends YoutubeArchiverEntityBase> List<Predicate> CreatePredicates(Root<T> root,
                                                                                          CriteriaBuilder builder,
                                                                                          List<SearchFilterTerm> fields)
    {
        // Predicates:  Get added to the query
        var predicates = new ArrayList<Predicate>();

        for (var field : fields)
        {
            switch (field.fieldType)
            {
                case Integer:
                {
                    var predicate = CreateComparisonQuery(root, builder,field.fieldComparison, field.fieldName, (Integer)field.fieldFilter);

                    if (predicate != null)
                        predicates.add(predicate);
                }
                break;
                case Double:
                {
                    var predicate = CreateComparisonQuery(root, builder,field.fieldComparison, field.fieldName, (Double)field.fieldFilter);

                    if (predicate != null)
                        predicates.add(predicate);
                }
                break;
                case Long:
                {
                    var predicate = CreateComparisonQuery(root, builder,field.fieldComparison, field.fieldName, (Long)field.fieldFilter);

                    if (predicate != null)
                        predicates.add(predicate);
                }
                break;
                case DateTime:
                {
                    var predicate = CreateComparisonQuery(root, builder,field.fieldComparison, field.fieldName, (Instant)field.fieldFilter);

                    if (predicate != null)
                        predicates.add(predicate);
                }
                break;
                case Timestamp:
                {
                    var predicate = CreateComparisonQuery(root, builder,field.fieldComparison, field.fieldName, (LocalTime)field.fieldFilter);

                    if (predicate != null)
                        predicates.add(predicate);
                }
                break;
                case String:
                {
                    var predicate = CreateStringOperation(root, builder, field.stringOperation, field.fieldName, (String)field.fieldFilter);

                    if (predicate != null)
                        predicates.add(predicate);
                }
                break;
                case Boolean:
                {
                    // Boolean (Equals)
                    predicates.add(builder.equal(root.get(field.fieldName), (Boolean)field.fieldFilter));
                }
                break;
                default:
                    throw new IllegalArgumentException("Unknown query field operator: " + field.fieldType);
            }
        }

        return predicates;
    }

    private static <T extends YoutubeArchiverEntityBase, V extends Comparable<V>> Predicate CreateComparisonQuery(Root<T> root,
                                                                                            CriteriaBuilder builder,
                                                                                            SearchFilterComparison operator,
                                                                                            String fieldName,
                                                                                            V fieldValue)
    {
        switch (operator)
        {
            case None:
            {
                return null;
            }
            case LessThan:
            {
                return builder.lessThan(root.get(fieldName),fieldValue);
            }
            case LessThanOrEqual:
            {
                return builder.lessThanOrEqualTo(root.get(fieldName), fieldValue);
            }
            case Equals:
            {
                return builder.equal(root.get(fieldName), fieldValue);
            }
            case GreaterThan:
            {
                return builder.greaterThan(root.get(fieldName), fieldValue);
            }
            case GreaterThanOrEqual:
            {
                return builder.greaterThanOrEqualTo(root.get(fieldName), fieldValue);
            }
            default:
                throw new IllegalArgumentException("Unhandled field operator: " + operator);
        }
    }

    private static <T extends YoutubeArchiverEntityBase, V extends Comparable<V>> Predicate CreateStringOperation(Root<T> root,
                                                                                          CriteriaBuilder builder,
                                                                                          SearchFilterStringOperation stringOperation,
                                                                                          String fieldName,
                                                                                          V fieldValue)
    {
        switch (stringOperation)
        {
            case None:
            {
                return null;
            }
            case Equals:
            {
                return builder.equal(root.get(fieldName), fieldValue);
            }
            case Like:
            {
                return builder.like(root.get(fieldName), "%" + fieldValue.toString() + "%");
            }
            case Contains:
            {
                return builder.like(root.get(fieldName), fieldValue.toString());
            }
            default:
                throw new IllegalArgumentException("Unhandled string operation: " + stringOperation);
        }
    }
}
