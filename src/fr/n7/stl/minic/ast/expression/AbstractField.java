package fr.n7.stl.minic.ast.expression;

import fr.n7.stl.minic.ast.SemanticsUndefinedException;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.minic.ast.type.NamedType;
import fr.n7.stl.minic.ast.type.RecordType;
import fr.n7.stl.minic.ast.type.AtomicType;
import fr.n7.stl.util.Logger;
import fr.n7.stl.minic.ast.type.declaration.FieldDeclaration;

/**
 * Common elements between left (Assignable) and right (Expression) end sides of assignments. These elements
 * share attributes, toString and getType methods.
 * @author Marc Pantel
 *
 */
public abstract class AbstractField<RecordKind extends Expression> implements Expression {

	protected RecordKind record;
	protected String name;
	protected FieldDeclaration field;
	
	/**
	 * Construction for the implementation of a record field access expression Abstract Syntax Tree node.
	 * @param _record Abstract Syntax Tree for the record part in a record field access expression.
	 * @param _name Name of the field in the record field access expression.
	 */
	public AbstractField(RecordKind _record, String _name) {
		this.record = _record;
		this.name = _name;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return this.record + "." + this.name;
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.expression.Expression#collect(fr.n7.stl.block.ast.scope.HierarchicalScope)
	 */
	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		//throw new SemanticsUndefinedException( "collect is undefined in AbstractField.");
		return (this.record.collectAndPartialResolve(_scope));
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.expression.Expression#resolve(fr.n7.stl.block.ast.scope.HierarchicalScope)
	 */
	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		//throw new SemanticsUndefinedException( "resolve is undefined in AbstractField.");
		Boolean ok = this.record.completeResolve(_scope);
		Type t = this.record.getType();
		if(t instanceof NamedType ) {
			t = ((NamedType)t).getType();
			return ok && true;
		}
		if (t instanceof RecordType) {
			RecordType rt = (RecordType)t;
			rt.computeOffsets();  // Calcul des offsets
			if(rt.contains(this.name)){
				this.field = rt.get(this.name);
				return ok && true;
			}
		}
		Logger.error("Type Record error detected");
		return false;
	}

	/**
	 * Synthesized Semantics attribute to compute the type of an expression.
	 * @return Synthesized Type of the expression.
	 */
	public Type getType() {
		//throw new SemanticsUndefinedException( "getType is undefined in FieldAccess.");
		if(this.field == null) {
			return AtomicType.ErrorType;
		} 
		else {
			return this.field.getType();
		}
		// Type rec = this.record.getType();
		// if (rec instanceof NamedType) {
		// 	rec = ((NamedType) rec).getType();
		// }
		// RecordType r = (RecordType) rec;
		// if (r instanceof RecordType) {
		// 	FieldDeclaration f = r.get(name);
		// 	return f.getType();
		// } else {
		// 	return AtomicType.ErrorType;
		// }
	}

}